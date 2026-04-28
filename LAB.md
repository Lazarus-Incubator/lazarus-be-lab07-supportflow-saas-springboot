# Laboratorio SupportFlow SaaS API

## Contexto

SupportFlow es una plataforma SaaS B2B para atención de incidencias, consultas y solicitudes de soporte técnico de clientes empresariales. La API expone autenticación, gestión de tickets, comentarios, ambientes, customers y flujo operativo de soporte.

La versión actual del proyecto levanta correctamente, autentica usuarios, carga datos semilla y expone Swagger. Sin embargo, negocio y QA han reportado comportamientos inconsistentes durante pruebas funcionales y de regresión.

## Situación reportada

Durante la operación se han observado síntomas como estos:

- tickets que parecen aceptar asociaciones o transiciones fuera del flujo esperado
- respuestas de error no siempre consistentes entre endpoints
- diferencias entre lo que un rol debería ver y lo que realmente puede consultar
- comentarios visibles para perfiles que no deberían acceder a toda la conversación
- fechas SLA que en algunos casos no coinciden con las reglas acordadas
- filtros de búsqueda que no siempre reflejan exactamente los parámetros enviados

## Reglas de negocio esperadas

El sistema debe respetar, entre otras, estas reglas:

- solo customers activos pueden abrir tickets
- solo productos activos deben recibir tickets nuevos
- si un ticket referencia un environment, debe ser compatible con el customer y el producto del caso
- CUSTOMER_USER solo trabaja sobre su propio customer
- SUPPORT_AGENT solo debe operar tickets asignados a ese agente
- comentarios internos no deben exponerse a usuarios customer
- CLOSED y CANCELLED deben comportarse como estados finales
- el contrato de errores debe ser uniforme
- el cálculo de SLA debe respetar prioridad y tiempos establecidos

## Ruta sugerida de trabajo

1. Levanta PostgreSQL y la aplicación.
2. Autentícate con distintos roles desde Swagger o desde `evidence/requests.http`.
3. Recorre el flujo de tickets completo y compara el comportamiento observado con las reglas de negocio.
4. Reproduce casos borde con customers, products, environments, comentarios y transiciones.
5. Identifica causas técnicas reales en services, seguridad, validaciones y manejo de errores.
6. Corrige los problemas encontrados.
7. Agrega o fortalece pruebas automáticas que eviten regresiones.
8. Documenta tus hallazgos y decisiones técnicas.

## Entregables

- código corregido
- pruebas ejecutando correctamente
- archivo `HALLAZGOS.md` completado
- archivo `DECISIONES.md` completado
- evidencia de validación manual o automatizada

## Checklist mínimo

- la aplicación levanta
- login funciona
- Swagger funciona
- los datos semilla cargan
- se reprodujeron y corrigieron los comportamientos reportados
- se revisó seguridad por rol y por customer
- se revisó visibilidad de comentarios
- se revisó el flujo de estados del ticket
- se revisó el contrato uniforme de errores
- se dejó evidencia de validación

## Criterios de evaluación

- comprensión del dominio y del flujo de soporte
- calidad del diagnóstico técnico
- corrección de reglas de negocio y seguridad
- robustez de la solución aplicada
- claridad de la documentación entregada
- calidad de la validación final
