# Лабораторна №4.

## Запуск

```
mvn spring-boot:run
```

Outputs:

1. Перший запуск: `mvn spring-boot:run`

   ![Перший запуск: лог чанків і підсумок](outputs/1.1.png)

   ![Перший запуск: таблиці students, audit_log та error.log](outputs/1.2.png)

2. Повторний запуск без видалення `data/` (ідемпотентність): `mvn spring-boot:run`

   ![Повторний запуск: дублікатів немає](outputs/2.1.png)

3. Retry: видалити `data/`, потім `mvn spring-boot:run "-Dspring-boot.run.arguments=--app.simulate-db-failure=true"`

   ![Retry: повторна спроба та статус RETRY](outputs/3.1.png)