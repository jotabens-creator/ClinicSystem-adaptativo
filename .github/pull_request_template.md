## Qué cambia
<!-- Resumen en 2-3 líneas. Enlaza el issue: Closes #N -->

## Por qué
<!-- Problema que resuelve o requisito de la consigna que cubre -->

## Módulos tocados
- [ ] plugin-api  - [ ] domain  - [ ] adaptive-core  - [ ] plugins-java
- [ ] plugins-scala  - [ ] persistence  - [ ] launcher  - [ ] docs

## Cómo probarlo
```
./mvnw clean verify
```
<!-- Escenario manual o clase de prueba que lo demuestra -->

## Checklist
- [ ] `./mvnw clean verify` pasa en Java 21
- [ ] Agregué o actualicé pruebas JUnit 5
- [ ] El núcleo sigue sin conocer clases concretas de plugins
- [ ] Actualicé UML / docs si cambió el diseño
- [ ] No hay credenciales ni archivos `.env` / `.db` en el commit
- [ ] Un compañero revisó este PR
