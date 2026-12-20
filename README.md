# Лабораторна №4.

## Запуск

```
mvn spring-boot:run
```

Outputs:

1. Перший запуск: `mvn spring-boot:run`
2. Повторний запуск без видалення `data/` (ідемпотентність): `mvn spring-boot:run`
3. Retry: видалити `data/`, потім `mvn spring-boot:run "-Dspring-boot.run.arguments=--app.simulate-db-failure=true"`

