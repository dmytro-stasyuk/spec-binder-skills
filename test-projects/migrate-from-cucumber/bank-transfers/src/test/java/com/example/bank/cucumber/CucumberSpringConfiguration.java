package com.example.bank.cucumber;

import com.example.bank.fx.ExchangeRateClient;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** The Spring context every scenario runs in. The exchange-rate service is never called for real. */
@CucumberContextConfiguration
@SpringBootTest
@AutoConfigureMockMvc
public class CucumberSpringConfiguration {

    @MockitoBean
    ExchangeRateClient exchangeRateClient;
}
