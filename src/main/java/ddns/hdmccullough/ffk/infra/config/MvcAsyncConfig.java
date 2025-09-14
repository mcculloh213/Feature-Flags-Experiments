package ddns.hdmccullough.ffk.infra.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
class MvcAsyncConfig implements WebMvcConfigurer {
  private final AsyncTaskExecutor applicationTaskExecutor;
  MvcAsyncConfig(AsyncTaskExecutor applicationTaskExecutor) { this.applicationTaskExecutor = applicationTaskExecutor; }

  @Override
  public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
    configurer.setTaskExecutor(applicationTaskExecutor);
    configurer.setDefaultTimeout(60_000); // 60s
  }
}