package campuspulse.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import campuspulse.service.AuthenticationService;
import campuspulse.service.DataService;
import campuspulse.service.RankingService;
import campuspulse.service.ReportService;

@SpringBootApplication
public class WebApplication {
    public static void main(String[] args) {
        SpringApplication.run(WebApplication.class, args);
    }

    @Bean
    public DataService dataService() {
        return new DataService();
    }

    @Bean
    public AuthenticationService authenticationService() {
        return new AuthenticationService();
    }

    @Bean
    public RankingService rankingService(DataService dataService) {
        return new RankingService(dataService);
    }

    @Bean
    public ReportService reportService(DataService dataService, RankingService rankingService) {
        return new ReportService(dataService, rankingService);
    }
}
