# Portales — viaje con validación de acceso

Se agrega PortalTravelService y /aeportal travel <id>.

El servicio comprueba en el servidor:
1. Que el portal exista.
2. Que el jugador esté en el mundo de origen.
3. Que cumpla la regla de permisos e invitación.
4. Que el mundo de destino esté cargado.
5. Que el teletransporte se complete.

Limitación conocida: el proveedor de facciones aún no está conectado. Las reglas que exijan facción no deben considerarse operativas hasta integrar esa API; el adaptador no inventa pertenencias.