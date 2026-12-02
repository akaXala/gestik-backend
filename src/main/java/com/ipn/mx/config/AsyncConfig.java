package com.ipn.mx.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/** Activa @Async; el tamaño del pool se define en application.properties (spring.task.execution.pool.*). */
@Configuration
@EnableAsync
public class AsyncConfig {
}
