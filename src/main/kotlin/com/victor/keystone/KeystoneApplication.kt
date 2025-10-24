package com.victor.keystone

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.runApplication
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

@SpringBootApplication(scanBasePackages = ["com.victor.keystone"])
@EntityScan("com.victor.keystone.model")
@EnableJpaRepositories("com.victor.keystone.repository")
class KeystoneApplication

fun main(args: Array<String>) {
	runApplication<KeystoneApplication>(*args)
    print("Hello World!")
}
