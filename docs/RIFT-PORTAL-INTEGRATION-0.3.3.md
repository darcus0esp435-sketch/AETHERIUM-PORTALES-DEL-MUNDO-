# Portales 0.3.3 — integración con Grietas

Los portales permanentes siguen usando `/aeportal travel <id>`.

Los portales temporales `rift:<id>` se registran y eliminan mediante `RiftPortalBridge`. El viaje genérico rechaza cualquier portal TEMPORARY con `RIFT_JOIN_REQUIRED`; así no se puede saltar la validación de rango de Grietas usando /aeportal travel.

La entrada efectiva debe pasar por `RiftParticipationService.join(Player, AdventurerTier)` en AETHERIUM-GRIETAS. La conexión con el proveedor autoritativo de rangos de AETHERIUM-CHARACTERS sigue siendo una integración pendiente; no se acepta el rango escrito por el jugador.
