package dev.flexmodel.common.config;

import io.agroal.api.AgroalDataSource;
import io.agroal.api.configuration.supplier.AgroalConnectionFactoryConfigurationSupplier;
import io.agroal.api.configuration.supplier.AgroalConnectionPoolConfigurationSupplier;
import io.agroal.api.configuration.supplier.AgroalDataSourceConfigurationSupplier;
import io.agroal.api.security.NamePrincipal;
import io.agroal.api.security.SimplePassword;

import java.sql.Driver;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ServiceLoader;

/**
 * Agroal 连接池工厂，统一管理 DataSource 的创建与池化参数配置。
 *
 * @author cjbi
 */
public final class AgroalDataSourceFactory {

  private AgroalDataSourceFactory() {
  }

  /**
   * 创建标准配置的 AgroalDataSource，用于应用正常运行时数据库访问。
   */
  public static AgroalDataSource createDataSource(String url, String username, String password) {
    EngineConfig.ensureSqliteParentDir(url);
    return buildDataSource(url, username, password,
      Duration.ofMinutes(10),   // maxLifetime
      Duration.ofMinutes(5)     // reapTimeout (idle)
    );
  }

  /**
   * 创建系统管理用的短存活 AgroalDataSource，用于 Schema DDL 操作。
   */
  public static AgroalDataSource createSystemDataSource(String url, String username, String password) {
    EngineConfig.ensureSqliteParentDir(url);
    return buildDataSource(url, username, password,
      Duration.ofSeconds(30),   // maxLifetime (短存活)
      Duration.ofMinutes(5)     // reapTimeout
    );
  }

  private static AgroalDataSource buildDataSource(String url, String username, String password,
                                                  Duration maxLifetime, Duration reapTimeout) {
    AgroalDataSourceConfigurationSupplier config = new AgroalDataSourceConfigurationSupplier();
    AgroalConnectionPoolConfigurationSupplier poolConfig = config.connectionPoolConfiguration();
    AgroalConnectionFactoryConfigurationSupplier factoryConfig = poolConfig.connectionFactoryConfiguration();

    factoryConfig.jdbcUrl(url);
    if (username != null && !username.isEmpty()) {
      factoryConfig.principal(new NamePrincipal(username));
    }
    if (password != null && !password.isEmpty()) {
      factoryConfig.credential(new SimplePassword(password));
    }

    // 连接池参数
    poolConfig.maxSize(100);
    poolConfig.minSize(0);
    poolConfig.initialSize(0);
    poolConfig.acquisitionTimeout(Duration.ofSeconds(10));   // connectionTimeout
    poolConfig.maxLifetime(maxLifetime);
    poolConfig.reapTimeout(reapTimeout);                     // idleTimeout
    poolConfig.leakTimeout(Duration.ofSeconds(60));          // leakDetectionThreshold
    poolConfig.validationTimeout(Duration.ofSeconds(3));     // validationTimeout

    try {
      // Quarkus 重新加载应用时，DriverManager 可能只保留上一个类加载器注册的驱动。
      for (Driver driver : ServiceLoader.load(Driver.class, AgroalDataSourceFactory.class.getClassLoader())) {
        if (driver.acceptsURL(url)) {
          factoryConfig.connectionProviderClass(driver.getClass());
          break;
        }
      }
      return AgroalDataSource.from(config);
    } catch (SQLException e) {
      throw new RuntimeException("Failed to create AgroalDataSource: " + e.getMessage(), e);
    }
  }
}
