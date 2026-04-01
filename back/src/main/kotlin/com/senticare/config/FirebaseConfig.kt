package com.senticare.config

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.springframework.core.io.Resource
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.beans.factory.annotation.Value

@Configuration
class FirebaseConfig {
    @Bean
    fun firebaseApp(@Value("classpath:firebase-service-account.json") resource: Resource): FirebaseApp {
        val options = FirebaseOptions.builder()
            .setCredentials(GoogleCredentials.fromStream(resource.inputStream))
            .build()
        return if (FirebaseApp.getApps().isEmpty()) FirebaseApp.initializeApp(options)
        else FirebaseApp.getInstance()
    }
}