# Portales 0.3.1 — puente de Grietas

`RiftPortalBridge` proporciona un adaptador pequeño para que AETHERIUM-GRIETAS registre su portal temporal en este plugin.

- Genera IDs aislados con el prefijo `rift:`.
- Registra el portal mediante `registerRift`, conservando la duración fija de una hora.
- Permite comprobar que el registro es temporal.
- Delega la expiración al registro de portales.

Los portales principales permanentes no se modifican. El puente es una API de integración; el enlace automático entre ambos plugins requiere que Grietas lo invoque mediante el proveedor de servicios acordado.
