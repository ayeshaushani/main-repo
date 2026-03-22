module.exports = {
  apps: [
    {
      name: 'config-server',
      script: 'java',
      args: '-jar /opt/eca/config-server/config-server-1.0.0.jar',
      cwd: '/opt/eca/config-server',
      interpreter: 'none',
      watch: false,
      autorestart: true,
      restart_delay: 5000,
      max_restarts: 10,
      log_file: '/var/log/eca/config-server.log',
      out_file: '/var/log/eca/config-server-out.log',
      error_file: '/var/log/eca/config-server-err.log',
      log_date_format: 'YYYY-MM-DD HH:mm:ss',
      env: {
        NODE_ENV: 'production',
        JAVA_OPTS: '-Xms256m -Xmx512m'
      }
    },
    {
      name: 'eureka-server',
      script: 'java',
      args: '-jar /opt/eca/eureka-server/eureka-server-1.0.0.jar',
      cwd: '/opt/eca/eureka-server',
      interpreter: 'none',
      watch: false,
      autorestart: true,
      restart_delay: 8000,
      max_restarts: 10,
      log_file: '/var/log/eca/eureka-server.log',
      out_file: '/var/log/eca/eureka-server-out.log',
      error_file: '/var/log/eca/eureka-server-err.log',
      log_date_format: 'YYYY-MM-DD HH:mm:ss',
      env: {
        NODE_ENV: 'production',
        JAVA_OPTS: '-Xms256m -Xmx512m'
      }
    },
    {
      name: 'api-gateway',
      script: 'java',
      args: '-jar /opt/eca/api-gateway/api-gateway-1.0.0.jar',
      cwd: '/opt/eca/api-gateway',
      interpreter: 'none',
      watch: false,
      autorestart: true,
      restart_delay: 10000,
      max_restarts: 10,
      log_file: '/var/log/eca/api-gateway.log',
      out_file: '/var/log/eca/api-gateway-out.log',
      error_file: '/var/log/eca/api-gateway-err.log',
      log_date_format: 'YYYY-MM-DD HH:mm:ss',
      env: {
        NODE_ENV: 'production',
        JAVA_OPTS: '-Xms256m -Xmx512m'
      }
    },
    {
      name: 'user-service',
      script: 'java',
      args: '-jar /opt/eca/user-service/user-service-1.0.0.jar',
      cwd: '/opt/eca/user-service',
      interpreter: 'none',
      watch: false,
      autorestart: true,
      restart_delay: 12000,
      max_restarts: 10,
      log_file: '/var/log/eca/user-service.log',
      out_file: '/var/log/eca/user-service-out.log',
      error_file: '/var/log/eca/user-service-err.log',
      log_date_format: 'YYYY-MM-DD HH:mm:ss',
      env: {
        NODE_ENV: 'production',
        JAVA_OPTS: '-Xms512m -Xmx1g'
      }
    },
    {
      name: 'product-service',
      script: 'java',
      args: '-jar /opt/eca/product-service/product-service-1.0.0.jar',
      cwd: '/opt/eca/product-service',
      interpreter: 'none',
      watch: false,
      autorestart: true,
      restart_delay: 12000,
      max_restarts: 10,
      log_file: '/var/log/eca/product-service.log',
      out_file: '/var/log/eca/product-service-out.log',
      error_file: '/var/log/eca/product-service-err.log',
      log_date_format: 'YYYY-MM-DD HH:mm:ss',
      env: {
        NODE_ENV: 'production',
        JAVA_OPTS: '-Xms512m -Xmx1g'
      }
    },
    {
      name: 'order-service',
      script: 'java',
      args: '-jar /opt/eca/order-service/order-service-1.0.0.jar',
      cwd: '/opt/eca/order-service',
      interpreter: 'none',
      watch: false,
      autorestart: true,
      restart_delay: 12000,
      max_restarts: 10,
      log_file: '/var/log/eca/order-service.log',
      out_file: '/var/log/eca/order-service-out.log',
      error_file: '/var/log/eca/order-service-err.log',
      log_date_format: 'YYYY-MM-DD HH:mm:ss',
      env: {
        NODE_ENV: 'production',
        JAVA_OPTS: '-Xms512m -Xmx1g'
      }
    }
  ]
};
