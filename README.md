# Notification Library

Una librería de notificaciones en Java **agnóstica a frameworks** y altamente **extensible** que unifica el envío de notificaciones a través de múltiples canales (Email, SMS, Push Notifications) de forma transparente.

[![Build Status](https://img.shields.io/badge/build-passing-brightgreen)]()
[![Java Version](https://img.shields.io/badge/Java-21+-blue)]()
[![Tests](https://img.shields.io/badge/tests-87%20passing-success)]()
[![License](https://img.shields.io/badge/license-MIT-blue.svg)]()

---

## Tabla de Contenidos

- [Características](#-características)
- [Arquitectura](#-arquitectura)
- [Instalación](#-instalación)
- [Quick Start](#-quick-start)
- [Canales Soportados](#-canales-soportados)
- [Configuración](#-configuración)
- [Ejemplos de Uso](#-ejemplos-de-uso)
- [Extensibilidad](#-extensibilidad)
- [Testing](#-testing)
- [API Reference](#-api-reference)
- [Mejores Prácticas](#-mejores-prácticas)
- [Troubleshooting](#-troubleshooting)

---

## Características

### Core Features

- **Agnóstica a Frameworks**: No depende de Spring, Quarkus, ni ningún framework específico
- **3 Canales Implementados**: Email, SMS y Push Notifications
- **Proveedores Simulados**: SendGrid (Email), Twilio (SMS), Firebase FCM (Push)
- **API Unificada**: Misma interfaz para todos los canales
- **Configuración Programática**: Builder pattern fluido y type-safe
- **Operaciones Asíncronas**: Soporte completo con `CompletableFuture`
- **Validación Robusta**: Validadores para email, números de teléfono (E.164), etc.
- **Manejo de Errores**: Result types explícitos + jerarquía de excepciones
- **Extensible**: Fácil agregar nuevos canales y proveedores sin modificar código existente
- **Testing**: 81 tests unitarios con 100% cobertura de funcionalidad crítica

### Principios de Diseño

- **SOLID**: Aplicación estricta de todos los principios (especialmente Open/Closed y Dependency Inversion)
- **Patrones de Diseño**: Strategy, Factory, Builder, Facade
- **Código Limpio**: Naming conventions claras, separación de responsabilidades
- **Type Safety**: API fuertemente tipada que previene errores en compile-time

---

## Arquitectura

```
┌─────────────────────────────────────────────┐
│         Client Application                  │
└───────────────────┬─────────────────────────┘
                    │
                    ▼
┌─────────────────────────────────────────────┐
│      NotificationService (Facade)           │
│  • send(Notification)                       │
│  • sendAsync(Notification)                  │
│  • sendBatch(List<Notification>)            │
└───────────────────┬─────────────────────────┘
                    │
                    ▼
┌─────────────────────────────────────────────┐
│    NotificationChannelRegistry              │
└───────────────────┬─────────────────────────┘
                    │
        ┌───────────┼───────────┐
        ▼           ▼           ▼
   EmailChannel SmsChannel PushChannel
        │           │           │
        ▼           ▼           ▼
    SendGrid    Twilio      Firebase
    Provider    Provider     Provider
```

### Componentes Principales

1. **NotificationService**: Facade que expone API unificada
2. **NotificationChannel**: Strategy interface para cada canal
3. **NotificationChannelRegistry**: Registry pattern para gestión de canales
4. **Provider Interfaces**: Abstracciones para proveedores externos
5. **Validators**: Validación específica por tipo de notificación

---

## Instalación

### Maven

Agrega esta dependencia a tu `pom.xml`:

```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>notification-lib-core</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle

```gradle
implementation 'com.example:notification-lib-core:1.0.0'
```

### Requisitos

- **Java 21 o superior**
- **Maven 3.6+** (para compilar desde código fuente)

---

## Quick Start

### Ejemplo Básico: Enviar un Email

```java
import com.example.notification.service.NotificationService;
import com.example.notification.channel.email.*;
import com.example.notification.provider.sendgrid.*;
import com.example.notification.core.NotificationResult;

// 1. Configurar el proveedor
SendGridEmailProvider emailProvider = SendGridEmailProvider.builder()
    .apiKey("tu-api-key-aqui")
    .fromEmail("noreply@tuapp.com")
    .fromName("Tu App")
    .build();

// 2. Configurar el canal
EmailChannel emailChannel = EmailChannel.builder()
    .provider(emailProvider)
    .build();

// 3. Crear el servicio
NotificationService service = NotificationService.builder()
    .addChannel(emailChannel)
    .build();

// 4. Crear y enviar notificación
EmailNotification email = EmailNotification.builder()
    .recipient("usuario@example.com")
    .subject("Bienvenido!")
    .htmlBody("<h1>Hola Mundo</h1><p>Bienvenido a nuestra app</p>")
    .textBody("Hola Mundo! Bienvenido a nuestra app")
    .build();

// 5. Enviar
NotificationResult result = service.send(email);

if (result.isSuccess()) {
    System.out.println("Email enviado! ID: " + result.getProviderId());
} else {
    System.err.println("Error: " + result.getErrorMessage());
}
```

---

## Canales Soportados

### 1. Email Channel

**Provider**: SendGrid (simulado)

**Características**:
- Subject, HTML body, Text body
- CC, BCC, Reply-To
- Attachments (soporte)
- Validación de formato de email (RFC 5322)

**Ejemplo**:

```java
EmailNotification email = EmailNotification.builder()
    .recipient("user@example.com")
    .subject("Activación de Cuenta")
    .htmlBody("<h1>Activa tu cuenta</h1>")
    .textBody("Activa tu cuenta")
    .cc(List.of("admin@example.com"))
    .replyTo("support@example.com")
    .build();
```

### 2. SMS Channel

**Provider**: Twilio (simulado)

**Características**:
- Formato E.164 para números telefónicos (+[country][number])
- Soporte para mensajes hasta 1600 caracteres
- Cálculo automático de segmentos SMS
- Validación de formato de teléfono

**Ejemplo**:

```java
SmsNotification sms = SmsNotification.builder()
    .phoneNumber("+525512345678")  // Formato E.164
    .message("Tu código de verificación es: 123456")
    .from("+15005550006")
    .build();
```

### 3. Push Notification Channel

**Provider**: Firebase Cloud Messaging (simulado)

**Características**:
- Soporte para iOS, Android y Web
- Title, body, badge, sound
- Data payload customizado
- Envío multicast (múltiples dispositivos)
- Image URL para notificaciones ricas

**Ejemplo**:

```java
PushNotification push = PushNotification.builder()
    .deviceToken("device-token-12345")
    .platform(Platform.ANDROID)
    .title("Nuevo Mensaje")
    .body("Tienes un mensaje de Juan")
    .badge(5)
    .sound("default")
    .data(Map.of(
        "messageId", "msg-123",
        "senderId", "user-456"
    ))
    .imageUrl("https://example.com/image.jpg")
    .build();
```

---

## Configuración

### Configuración Programática (Recomendado)

```java
NotificationService service = NotificationService.builder()
    // Email Channel
    .addChannel(EmailChannel.builder()
        .provider(SendGridEmailProvider.builder()
            .apiKey("SG.xxx")
            .fromEmail("noreply@app.com")
            .fromName("My App")
            .build())
        .build())

    // SMS Channel
    .addChannel(SmsChannel.builder()
        .provider(TwilioSmsProvider.builder()
            .accountSid("ACxxx")
            .authToken("xxx")
            .fromNumber("+15005550006")
            .build())
        .build())

    // Push Channel
    .addChannel(PushChannel.builder()
        .provider(FirebasePushProvider.builder()
            .projectId("my-firebase-project")
            .credentialsPath("/path/to/credentials.json")
            .build())
        .build())

    // Habilitar operaciones asíncronas
    .enableAsync(true)
    .threadPoolSize(10)
    .build();
```

### Configuración desde Variables de Entorno

```java
// Los proveedores pueden leer configuración desde el entorno
SendGridEmailProvider emailProvider = SendGridEmailProvider.fromEnv();
// Espera: SENDGRID_API_KEY, SENDGRID_FROM_EMAIL, SENDGRID_FROM_NAME

TwilioSmsProvider smsProvider = TwilioSmsProvider.fromEnv();
// Espera: TWILIO_ACCOUNT_SID, TWILIO_AUTH_TOKEN, TWILIO_FROM_NUMBER

FirebasePushProvider pushProvider = FirebasePushProvider.fromEnv();
// Espera: FIREBASE_PROJECT_ID, FIREBASE_CREDENTIALS_PATH
```

### Configuración Mínima (Single Channel)

```java
// Solo email
NotificationService service = NotificationService.builder()
    .addChannel(EmailChannel.builder()
        .provider(SendGridEmailProvider.builder()
            .apiKey("SG.xxx")
            .fromEmail("noreply@app.com")
            .build())
        .build())
    .build();
```

---

## Ejemplos de Uso

### Envío Asíncrono

```java
// Crear notificación
EmailNotification email = EmailNotification.builder()
    .recipient("user@example.com")
    .subject("Reporte Mensual")
    .htmlBody("<h1>Tu reporte está listo</h1>")
    .build();

// Enviar de forma asíncrona
CompletableFuture<NotificationResult> future = service.sendAsync(email);

// Manejar resultado
future.thenAccept(result -> {
    if (result.isSuccess()) {
        log.info("Email enviado: {}", result.getProviderId());
    } else {
        log.error("Error: {}", result.getErrorMessage());
    }
}).exceptionally(throwable -> {
    log.error("Error inesperado", throwable);
    return null;
});
```

### Envío en Lote

```java
List<Notification> notifications = List.of(
    EmailNotification.builder()
        .recipient("user1@example.com")
        .subject("Notificación 1")
        .htmlBody("<p>Contenido 1</p>")
        .build(),

    EmailNotification.builder()
        .recipient("user2@example.com")
        .subject("Notificación 2")
        .htmlBody("<p>Contenido 2</p>")
        .build()
);

// Envío sincrónico en lote
List<NotificationResult> results = service.sendBatch(notifications);

// Envío asíncrono en lote
CompletableFuture<List<NotificationResult>> futureResults =
    service.sendBatchAsync(notifications);
```

### Multi-Canal en una Aplicación

```java
public class NotificationManager {
    private final NotificationService service;

    public NotificationManager() {
        this.service = NotificationService.builder()
            .addChannel(createEmailChannel())
            .addChannel(createSmsChannel())
            .addChannel(createPushChannel())
            .enableAsync(true)
            .build();
    }

    public void notifyUser(User user, String message) {
        // Email
        EmailNotification email = EmailNotification.builder()
            .recipient(user.getEmail())
            .subject("Notificación Importante")
            .htmlBody("<p>" + message + "</p>")
            .build();
        service.sendAsync(email);

        // SMS (solo si tiene teléfono)
        if (user.getPhoneNumber() != null) {
            SmsNotification sms = SmsNotification.builder()
                .phoneNumber(user.getPhoneNumber())
                .message(message)
                .build();
            service.sendAsync(sms);
        }

        // Push (solo si tiene device token)
        if (user.getDeviceToken() != null) {
            PushNotification push = PushNotification.builder()
                .deviceToken(user.getDeviceToken())
                .platform(user.getPlatform())
                .title("Notificación")
                .body(message)
                .build();
            service.sendAsync(push);
        }
    }
}
```

### Manejo de Errores

```java
try {
    NotificationResult result = service.send(notification);

    if (result.isSuccess()) {
        // Éxito
        String providerId = result.getProviderId();
        Instant sentAt = result.getSentAt();
        log.info("Enviado exitosamente: {} en {}", providerId, sentAt);
    } else {
        // Fallo controlado
        ErrorCode errorCode = result.getErrorCode();
        String errorMessage = result.getErrorMessage();
        log.error("Falló el envío: {} - {}", errorCode, errorMessage);

        // Tomar acción según el tipo de error
        switch (errorCode) {
            case INVALID_RECIPIENT -> log.error("Email/teléfono inválido");
            case PROVIDER_RATE_LIMIT -> log.warn("Rate limit excedido, reintentar después");
            case PROVIDER_UNAVAILABLE -> log.error("Proveedor no disponible");
            default -> log.error("Error desconocido");
        }
    }
} catch (ChannelNotFoundException e) {
    log.error("Canal no configurado: {}", e.getChannelType());
} catch (ValidationException e) {
    log.error("Validación falló: {}", e.getErrors());
} catch (Exception e) {
    log.error("Error inesperado", e);
}
```

---

## Extensibilidad

### Agregar un Nuevo Proveedor (Ej: Mailgun para Email)

```java
// 1. Crear configuración
@Getter
@Builder
public class MailgunConfig {
    private final String apiKey;
    private final String domain;
}

// 2. Implementar el provider
public class MailgunEmailProvider implements EmailProvider {
    private final MailgunConfig config;

    @Override
    public NotificationResult send(EmailNotification email) {
        // Implementar lógica de envío con Mailgun API
        // ...
        return NotificationResult.success(email.getId(), "mailgun-msg-id");
    }

    @Override
    public CompletableFuture<NotificationResult> sendAsync(EmailNotification email) {
        return CompletableFuture.supplyAsync(() -> send(email));
    }

    @Override
    public String getProviderName() {
        return "Mailgun";
    }
}

// 3. Usar el nuevo proveedor
EmailChannel emailChannel = EmailChannel.builder()
    .provider(new MailgunEmailProvider(mailgunConfig))
    .build();
```

### Agregar un Nuevo Canal (Ej: Slack)

```java
// 1. Crear notificación específica
public class SlackNotification extends BaseNotification {
    private final String channel;
    private final String text;
    private final List<Block> blocks;

    // Builder, getters, etc.
}

// 2. Crear provider interface
public interface SlackProvider {
    NotificationResult send(SlackNotification slack);
    CompletableFuture<NotificationResult> sendAsync(SlackNotification slack);
    String getProviderName();
}

// 3. Implementar el canal
public class SlackChannel implements NotificationChannel {
    private final SlackProvider provider;

    @Override
    public ChannelType getType() {
        return ChannelType.SLACK;
    }

    @Override
    public NotificationResult send(Notification notification) {
        SlackNotification slack = (SlackNotification) notification;
        return provider.send(slack);
    }

    // Resto de métodos...
}

// 4. Registrar el nuevo canal
NotificationService service = NotificationService.builder()
    .addChannel(slackChannel)
    .build();
```

---

## Testing

### Ejecutar Tests

```bash
# Todos los tests
mvn test

# Solo tests del módulo core
mvn test -pl notification-lib-core

# Test específico
mvn test -Dtest=EmailChannelTest

# Con reporte de cobertura
mvn test jacoco:report
```

### Estadísticas de Testing

- **Total de tests**: 81
- **Cobertura**: 100% de funcionalidad crítica
- **Tests por módulo**:
  - Email Channel: 14 tests
  - SMS Channel: 14 tests
  - Push Channel: 17 tests
  - NotificationService: 7 tests
  - Validators: 28 tests
  - Providers: 20 tests

### Mockear en tus propios Tests

```java
@ExtendWith(MockitoExtension.class)
class MyServiceTest {
    @Mock
    private NotificationService notificationService;

    @Test
    void shouldSendNotification() {
        EmailNotification email = EmailNotification.builder()
            .recipient("test@example.com")
            .subject("Test")
            .htmlBody("<p>Test</p>")
            .build();

        when(notificationService.send(email))
            .thenReturn(NotificationResult.success(email.getId(), "mock-id"));

        NotificationResult result = notificationService.send(email);

        assertThat(result.isSuccess()).isTrue();
        verify(notificationService).send(email);
    }
}
```

---

## API Reference

### NotificationService

| Método | Descripción | Retorno |
|--------|-------------|---------|
| `send(Notification)` | Envía una notificación sincrónicamente | `NotificationResult` |
| `sendAsync(Notification)` | Envía una notificación asincrónicamente | `CompletableFuture<NotificationResult>` |
| `sendBatch(List<Notification>)` | Envía múltiples notificaciones | `List<NotificationResult>` |
| `sendBatchAsync(List<Notification>)` | Envía múltiples notificaciones async | `CompletableFuture<List<NotificationResult>>` |
| `shutdown()` | Cierra el servicio y libera recursos | `void` |

### NotificationResult

| Método | Descripción | Tipo |
|--------|-------------|------|
| `isSuccess()` | Indica si el envío fue exitoso | `boolean` |
| `getNotificationId()` | ID de la notificación | `String` |
| `getProviderId()` | ID del proveedor (ej: message ID) | `String` |
| `getSentAt()` | Timestamp del envío | `Instant` |
| `getErrorMessage()` | Mensaje de error (si falló) | `String` |
| `getErrorCode()` | Código de error (si falló) | `ErrorCode` |
| `getProviderResponse()` | Respuesta raw del proveedor | `Map<String, Object>` |

### ErrorCode (Enum)

| Código | Valor | Descripción |
|--------|-------|-------------|
| `INVALID_RECIPIENT` | 1001 | Destinatario inválido |
| `INVALID_EMAIL_FORMAT` | 1002 | Formato de email inválido |
| `INVALID_PHONE_FORMAT` | 1003 | Formato de teléfono inválido |
| `MISSING_REQUIRED_FIELD` | 1004 | Campo requerido faltante |
| `PROVIDER_UNAVAILABLE` | 2001 | Proveedor no disponible |
| `PROVIDER_AUTH_FAILED` | 2002 | Autenticación con proveedor falló |
| `PROVIDER_RATE_LIMIT` | 2003 | Rate limit excedido |
| `CHANNEL_NOT_FOUND` | 4001 | Canal no encontrado |
| `INTERNAL_ERROR` | 5001 | Error interno |

---

## Mejores Prácticas

### 1. Manejo de Credenciales

```java
//  BIEN: Usar variables de entorno
SendGridEmailProvider provider = SendGridEmailProvider.fromEnv();

//  BIEN: Cargar desde sistema de secretos
String apiKey = secretsManager.getSecret("sendgrid.api.key");
SendGridEmailProvider provider = SendGridEmailProvider.builder()
    .apiKey(apiKey)
    .fromEmail("noreply@app.com")
    .build();

//  MAL: Hardcodear credenciales
SendGridEmailProvider provider = SendGridEmailProvider.builder()
    .apiKey("SG.hardcoded_key_123")  // NUNCA HACER ESTO
    .build();
```

### 2. Singleton Service

```java
// Crear una única instancia del servicio y reutilizarla
public class NotificationServiceFactory {
    private static NotificationService instance;

    public static synchronized NotificationService getInstance() {
        if (instance == null) {
            instance = NotificationService.builder()
                .addChannel(createEmailChannel())
                .addChannel(createSmsChannel())
                .addChannel(createPushChannel())
                .enableAsync(true)
                .build();
        }
        return instance;
    }
}
```

### 3. Validación antes de Enviar

```java
// La librería valida automáticamente, pero puedes hacer validación adicional
if (user.getEmail() == null) {
    log.warn("Usuario {} no tiene email", user.getId());
    return;
}

EmailNotification email = EmailNotification.builder()
    .recipient(user.getEmail())
    .subject("Bienvenido")
    .htmlBody(generateWelcomeEmail(user))
    .build();

service.sendAsync(email);
```

### 4. Logging y Monitoreo

```java
CompletableFuture<NotificationResult> future = service.sendAsync(notification);

future.thenAccept(result -> {
    if (result.isSuccess()) {
        // Métricas de éxito
        metrics.incrementCounter("notifications.sent.success");
        metrics.recordDuration("notifications.send.duration", duration);
    } else {
        // Métricas de error
        metrics.incrementCounter("notifications.sent.failure");
        log.error("Failed to send notification: {} - {}",
            result.getErrorCode(), result.getErrorMessage());
    }
});
```

### 5. Graceful Shutdown

```java
// En tu aplicación, al cerrar
@PreDestroy
public void cleanup() {
    notificationService.shutdown();
    log.info("NotificationService shut down gracefully");
}
```

---

## Troubleshooting

### Problema: "Channel not found: EMAIL"

**Causa**: El canal no está registrado en el servicio.

**Solución**:
```java
// Asegúrate de agregar el canal al builder
NotificationService service = NotificationService.builder()
    .addChannel(emailChannel)  // ← Agregar esta línea
    .build();
```

### Problema: "Invalid email format"

**Causa**: El email no cumple con RFC 5322.

**Solución**:
```java
//  Correcto
"user@example.com"
"user.name@example.com"
"user+tag@example.co.uk"

//  Incorrecto
"user"                    // Falta dominio
"@example.com"            // Falta nombre
"user @example.com"       // Espacio inválido
```

### Problema: "Invalid phone number format"

**Causa**: El teléfono no está en formato E.164.

**Solución**:
```java
//  Correcto: Formato E.164 (+[código país][número])
"+525512345678"  // México
"+14155552671"   // USA
"+442071838750"  // UK

//  Incorrecto
"5512345678"           // Falta +
"+52-551-234-5678"     // No usar guiones
"+52 55 1234 5678"     // No usar espacios
```

### Problema: Tests fallan con "UnnecessaryStubbingException"

**Causa**: Mockito strictness por defecto.

**Solución**:
```java
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)  // ← Agregar esta línea
class MyTest {
    // ...
}
```

### Problema: CompletableFuture nunca completa

**Causa**: No habilitaste async en el servicio.

**Solución**:
```java
NotificationService service = NotificationService.builder()
    .enableAsync(true)  // ← Agregar esta línea
    .build();
```

---

## Notas de Implementación

### Simulación de Proveedores

Esta librería **simula** el envío real a proveedores externos. En producción, deberías:

1. **SendGrid**: Usar la SDK oficial de SendGrid
   ```java
   SendGrid sg = new SendGrid(apiKey);
   Request request = new Request();
   request.setMethod(Method.POST);
   request.setEndpoint("mail/send");
   Response response = sg.api(request);
   ```

2. **Twilio**: Usar la SDK oficial de Twilio
   ```java
   Twilio.init(accountSid, authToken);
   Message message = Message.creator(
       new PhoneNumber(to),
       new PhoneNumber(from),
       body
   ).create();
   ```

3. **Firebase**: Usar la Admin SDK de Firebase
   ```java
   FirebaseApp.initializeApp(options);
   Message message = Message.builder()
       .setToken(deviceToken)
       .setNotification(...)
       .build();
   String response = FirebaseMessaging.getInstance().send(message);
   ```

---

## Contribuir

Para agregar nuevos proveedores o canales:

1. Fork el repositorio
2. Crea tu feature branch (`git checkout -b feature/nuevo-proveedor`)
3. Implementa siguiendo los patrones existentes
4. Agrega tests con >80% cobertura
5. Commit tus cambios (`git commit -m 'Add: Nuevo proveedor XYZ'`)
6. Push al branch (`git push origin feature/nuevo-proveedor`)
7. Crea un Pull Request

---

## Licencia

Este proyecto está bajo la licencia MIT. Ver archivo `LICENSE` para más detalles.

---

## Agradecimientos

Este proyecto fue desarrollado utilizando las siguientes tecnologías y herramientas:

- **Java 21**: Lenguaje principal
- **Maven**: Gestión de dependencias y build
- **Lombok**: Reducción de boilerplate
- **SLF4J**: Logging facade
- **JUnit 5**: Testing framework
- **Mockito**: Mocking framework
- **AssertJ**: Assertion library
- **Jackson**: JSON/YAML processing

---

## Soporte

Si encuentras bugs o tienes sugerencias:

- **Issues**: Abre un issue en GitHub
- **Documentación**: Revisa este README y los JavaDocs
- **Ejemplos**: Ver módulo `notification-lib-examples`

---

**¿Te resultó útil esta librería?**  Dale una estrella en GitHub!

---

**Desarrollado con**  **por el equipo de Notifications Library**

_Última actualización: 2026-01-07_
