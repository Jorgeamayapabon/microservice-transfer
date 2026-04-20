# Objetivo
Desarrollar un microservicio en Java
reactivo, con capacidad de conectarse a una base de datos
SQL de libre elección por parte del participante.

# Stack
Java
PostgreSQL

# Arquitectura
hexagonal

# Caracteristicas
✓Debe incluir una entidad "Transferencia" con los siguientes campos: id, origen,
destino, monto, moneda y estado.
✓Debe incluir una entidad "TransferenciaRechazada" con los mismos campos de
la entidad "Transferencia", adicionando los campos motivoRechazo y
fechaRechazo.
✓El microservicio debe exponer operaciones para crear, aceptar, rechazar y
modificar una transferencia.
✓Una transferencia en estado rechazada no podrá ser modificada.
✓Los registros de transferencias deben persistirse en la tabla transferencias.
✓Los registros de transferencias rechazadas deben persistirse en la tabla
transferencias_rechazadas.