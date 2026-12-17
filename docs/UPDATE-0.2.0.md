# Portales 0.2.0 — políticas de acceso

- Las reglas de acceso por portal se persisten en `portals.yml`.
- Cada regla contiene categoría, permiso requerido, facción requerida, invitación obligatoria y estado habilitado.
- Comandos: `/aeportal access <id> <categoría> <permiso|-> <facción|-> <invitación true|false>` y `/aeportal check <id>`.
- El permiso de invitación se representa por `aetherium.portals.invited.<id>`.
- La política se evalúa en el servidor y normaliza IDs de facción.
- Pruebas unitarias para acceso válido, invitaciones y portales deshabilitados.

**Alcance:** la comprobación de acceso ya está conectada al registro y al comando. El teletransporte físico y el proveedor de facciones se integrarán cuando el sistema de portales tenga sus puntos de entrada y la API de facciones.