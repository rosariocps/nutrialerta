# Guia de Despliegue - Migracion a MySQL

Esta guia te lleva paso a paso desde el estado actual hasta tener MySQL corriendo en el cluster K8s y el microservicio actualizado para usarlo.

**Antes de empezar, asegurate de estar conectada a la VPN WireGuard** (`ping 172.16.10.31` debe responder).

---

## FASE 1 - DESPLEGAR MYSQL EN EL CLUSTER

### 1.1 Verificar acceso al cluster

```powershell
kubectl get pods -n 2023400192
```

Debes ver el pod de `ucsm-demo` corriendo. Si no ves nada, revisa tu kubeconfig.

### 1.2 Aplicar el yaml de MySQL

Desde `C:\vpn\ProyectoFinal`:

```powershell
kubectl apply -f mysql-deployment.yaml
```

Deberia mostrar:
```
secret/mysql-secret created
persistentvolumeclaim/mysql-pvc created
deployment.apps/mysql created
service/mysql created
```

### 1.3 Verificar que MySQL este corriendo

```powershell
kubectl get pods -n 2023400192 -l app=mysql
```

Espera hasta ver `Running` y `1/1` en READY. Puede tardar 30-60 segundos la primera vez.

Si el estado queda en `Pending`, revisa:
```powershell
kubectl describe pod -n 2023400192 -l app=mysql
```

Probablemente sea porque no hay un StorageClass por defecto. Si es asi, ver la seccion de troubleshooting al final.

### 1.4 Cargar el esquema de tablas

Copia el archivo `schema.sql` al pod de MySQL:

```powershell
$MYSQL_POD = kubectl get pods -n 2023400192 -l app=mysql -o jsonpath='{.items[0].metadata.name}'
kubectl cp -n 2023400192 schema.sql "${MYSQL_POD}:/tmp/schema.sql"
```

Ejecutar el schema dentro del pod:

```powershell
kubectl exec -n 2023400192 -it $MYSQL_POD -- mysql -u root -pnutrialerta_root_2026 -e "source /tmp/schema.sql"
```

Verifica que las tablas se crearon:

```powershell
kubectl exec -n 2023400192 -it $MYSQL_POD -- mysql -u root -pnutrialerta_root_2026 nutrialerta -e "SHOW TABLES;"
```

Deberia mostrar 6 tablas: `alergias_usuario`, `condiciones_usuario`, `consumos`, `favoritos`, `preferencias_usuario`, `usuarios`.

---

## FASE 2 - ACTUALIZAR EL MICROSERVICIO

### 2.1 Reconstruir la imagen Docker

Desde `C:\vpn\ProyectoFinal` (donde esta el `Dockerfile`):

```powershell
docker build -t rosarioacp/mi-app:latest .
```

### 2.2 Publicar en Docker Hub

```powershell
docker push rosarioacp/mi-app:latest
```

### 2.3 Reiniciar el deployment para que use la nueva imagen

```powershell
kubectl rollout restart deployment/ucsm-demo -n 2023400192
```

### 2.4 Verificar que el microservicio arranco bien

```powershell
kubectl logs -n 2023400192 -l app=ucsm-demo --tail=30
```

Deberia mostrar:
```
Conexion a MySQL establecida correctamente
NutriAlerta backend corriendo en puerto 80
MySQL: conectado
```

Si dice `MySQL: desconectado (reintentando en segundo plano)`, revisa la seccion de troubleshooting.

---

## FASE 3 - PROBAR LOS ENDPOINTS

### 3.1 Verificar estado del backend

```powershell
curl http://172.16.10.31:32486/api/estado
```

Deberia devolver algo asi:
```json
{
  "servicio": "NutriAlerta Backend",
  "version": "1.1.0",
  "estado": "ok",
  "mysql": "conectado",
  ...
}
```

### 3.2 Crear un perfil de prueba

```powershell
curl -X POST http://172.16.10.31:32486/api/perfil `
  -H "Content-Type: application/json" `
  -d '{"firebase_uid":"prueba-uid-001","nombre":"Rosario","email":"rosario@ejemplo.com","fecha_nacimiento":"2000-01-01","sexo":"femenino","peso_kg":55,"altura_cm":160,"dieta":"normal","condiciones":["diabetes"],"alergias":["gluten"],"preferencias":["evitar_azucar"]}'
```

### 3.3 Obtener el perfil creado

```powershell
curl http://172.16.10.31:32486/api/perfil/prueba-uid-001
```

### 3.4 Agregar un favorito

```powershell
curl -X POST http://172.16.10.31:32486/api/favoritos/prueba-uid-001 `
  -H "Content-Type: application/json" `
  -d '{"codigo_barras":"7501055310562","nombre_producto":"Coca Cola","marca":"Coca Cola Company","nutriscore":"E"}'
```

### 3.5 Registrar un consumo

```powershell
curl -X POST http://172.16.10.31:32486/api/consumos/prueba-uid-001 `
  -H "Content-Type: application/json" `
  -d '{"codigo_barras":"7501055310562","nombre_producto":"Coca Cola","azucar_100g":10.6,"sodio_100g":0.01,"calorias_100g":42,"veredicto_color":"ROJO"}'
```

### 3.6 Ver estadisticas

```powershell
curl http://172.16.10.31:32486/api/consumos/prueba-uid-001/estadisticas?dias=7
```

---

## TROUBLESHOOTING

### El pod de MySQL queda en Pending

Es probable que el cluster no tenga un StorageClass por defecto. Opciones:

**Opcion A:** Preguntar al administrador del cluster (EPIS) cual StorageClass usar y editar el yaml para agregar `storageClassName: nombre-real` en la seccion del PVC.

**Opcion B:** Cambiar el yaml para usar un `emptyDir` (sin persistencia, los datos se pierden al reiniciar el pod). Reemplazar el bloque `volumes` por:

```yaml
      volumes:
        - name: mysql-storage
          emptyDir: {}
```

Y eliminar el `PersistentVolumeClaim` completo del yaml. Redesplegar con `kubectl apply -f mysql-deployment.yaml`.

### El microservicio no puede conectar a MySQL

Verificar que el Service `mysql` existe:
```powershell
kubectl get svc -n 2023400192
```

Deberia listar `mysql` con ClusterIP asignado.

Verificar que los pods pueden verse entre si:
```powershell
$UCSM_POD = kubectl get pods -n 2023400192 -l app=ucsm-demo -o jsonpath='{.items[0].metadata.name}'
kubectl exec -n 2023400192 -it $UCSM_POD -- sh
# Dentro del pod:
wget -O- mysql:3306
```

Si no conecta, reiniciar el deployment del microservicio:
```powershell
kubectl rollout restart deployment/ucsm-demo -n 2023400192
```

### Ver logs de MySQL

```powershell
kubectl logs -n 2023400192 -l app=mysql --tail=50
```

### Entrar a MySQL directamente

```powershell
$MYSQL_POD = kubectl get pods -n 2023400192 -l app=mysql -o jsonpath='{.items[0].metadata.name}'
kubectl exec -n 2023400192 -it $MYSQL_POD -- mysql -u root -pnutrialerta_root_2026 nutrialerta
```

Comandos utiles dentro:
```sql
SHOW TABLES;
SELECT * FROM usuarios;
SELECT * FROM consumos;
DESCRIBE usuarios;
```

### Borrar todo y empezar de nuevo

```powershell
kubectl delete -f mysql-deployment.yaml
kubectl apply -f mysql-deployment.yaml
# Y volver a cargar el schema
```

---

## CREDENCIALES DE MYSQL

Estan en el Secret `mysql-secret`:
- **root password:** `nutrialerta_root_2026`
- **user:** `nutrialerta`
- **password:** `nutrialerta_pass_2026`
- **database:** `nutrialerta`

El microservicio Node.js se conecta con el usuario `nutrialerta` (no root).

---

## ARQUITECTURA FINAL

```
Android App
    |
    | HTTPS/TLS
    v
Firebase Auth (login)

Android App
    |
    | HTTP (a traves de VPN WireGuard)
    v
172.16.10.31:32486 (Service ucsm-demo)
    |
    v
Pod ucsm-demo (Node.js + Express)
    |
    | mysql://mysql:3306
    v
Pod mysql (MySQL 8.0)
    |
    v
PersistentVolume (datos persistentes)
```

Toda la comunicacion con la base de datos MySQL viaja **dentro del cluster** (nunca sale a internet). Desde afuera solo se accede a traves de la VPN.
