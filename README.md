# Lazo Injector — Custom IoC Container

A lightweight Inversion of Control (IoC) container built from scratch in Java, inspired by Spring's core DI mechanics. It scans classes, resolves dependencies, manages bean lifecycles, and supports custom annotations — all without any framework dependencies.

## Features

- Constructor-based dependency injection
- Classpath scanning from both directories and JAR files
- Bean lifecycle callbacks (`@PostConstruct`, `@PreDestroy`)
- `@Bean` factory methods on service classes
- Custom annotation support — register your own service/bean annotations at runtime
- Runtime service reload (with optional cascading to dependants)
- Zero external dependencies

## Annotations

| Annotation | Target | Purpose |
|---|---|---|
| `@Service` | Class | Marks a class as a managed service |
| `@Bean` | Method | Declares a factory method that produces a managed bean |
| `@Inject` | Constructor | Selects a specific constructor for injection |
| `@PostConstruct` | Method | Called after the service is instantiated |
| `@PreDestroy` | Method | Called before the service is destroyed/reloaded |
| `@Begin` | Method | Entry-point marker |

## Project Structure

```
src/main/java/com/ioc/
├── annotations/          # @Service, @Bean, @Inject, @PostConstruct, @PreDestroy, @Begin
├── config/               # MagicConfig, CustomAnnotationsConfig, InstantiationConfiguration
├── models/               # ServiceDetails, ServiceBeanDetails, EnqueuedServiceDetails, Directory
├── services/             # Core interfaces + implementations
│   ├── ClassLocator      # Finds classes from dir/JAR (ClassLocatorDir, ClassLocatorJar)
│   ├── ServiceScanner    # Maps located classes → ServiceDetails
│   ├── InstantiationService     # Creates and destroys service instances
│   ├── ObjectInstantiationService # Handles constructor invocation
│   └── DependencyContainer      # Central registry — get, reload, query services
├── exceptions/           # BeanCreationException, InstantiationException, etc.
├── utils/                # Constructor comparator for dependency ordering
└── test/                 # Sample services (TestService1-3, ModelMapper, ContactTest3)
```

## Usage

### 1. Annotate your classes

```java
@Service
public class EmailService {
    public void send(String msg) { ... }
}

@Service
public class NotificationService {
    private final EmailService emailService;

    @Inject
    public NotificationService(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostConstruct
    public void init() {
        System.out.println("NotificationService ready");
    }
}
```

### 2. Declare beans via factory methods

```java
@Service
public class AppConfig {
    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }
}
```

### 3. Boot the container

```java
MagicConfig config = new MagicConfig().build();

// Scan and instantiate
DependencyContainer container = ...; // wire via InstantiationConfiguration
container.init(serviceDetailsList, instantiationService);

// Retrieve a service
NotificationService ns = container.getService(NotificationService.class);
```

### 4. Register custom annotations

```java
MagicConfig config = new MagicConfig();
config.customAnnotations().addCustomServiceAnnotation(MyComponent.class);
config.customAnnotations().addCustomBeanAnnotation(MyBean.class);
config.build();
```

### 5. Reload a service at runtime

```java
// Reload a single instance
container.reload(myService);

// Reload and cascade to all dependants
container.reload(myService, true);
```

## How It Works

1. **Class Location** — `ClassLocatorFactory` picks `ClassLocatorDir` or `ClassLocatorJar` depending on whether the classpath entry is a directory or a JAR.
2. **Scanning** — `ServicesScannerImpl` iterates located classes, checks for registered service annotations, and builds a `ServiceDetails` descriptor (target constructor, `@PostConstruct`/`@PreDestroy` methods, bean factory methods).
3. **Ordering** — Services are sorted by constructor parameter count so dependencies are instantiated before dependants.
4. **Instantiation** — `InstantiationServiceImpl` creates instances in order, resolves constructor arguments from already-instantiated services, then invokes `@PostConstruct`.
5. **Container** — `DependencyContainerImpl` holds all `ServiceDetails`, supports lookup by type or annotation, and handles reloads by calling `@PreDestroy` → re-instantiate → `@PostConstruct`.

## Building

```bash
mvn clean package
```

Output: `target/Ioc-1.0-SNAPSHOT.jar`

## Requirements

- Java 8+
- Maven 3+