const express = require('express');
const path = require('path');
const crypto = require('crypto');
const mysql = require('mysql2/promise');

const app = express();
const PORT = process.env.PORT || 80;

// Middleware para parsear JSON en request bodies (necesario para POST desde la app movil)
app.use(express.json());
// Middleware para parsear formularios (necesario para el login desde HTML)
app.use(express.urlencoded({ extended: true }));

// =====================================================================
// CONEXION A MYSQL
// =====================================================================
const mysqlConfig = {
    host: process.env.MYSQL_HOST || 'mysql',
    port: parseInt(process.env.MYSQL_PORT || '3306', 10),
    user: process.env.MYSQL_USER || 'nutrialerta',
    password: process.env.MYSQL_PASSWORD || 'nutrialerta_pass_2026',
    database: process.env.MYSQL_DATABASE || 'nutrialerta',
    waitForConnections: true,
    connectionLimit: 10,
    queueLimit: 0,
    charset: 'utf8mb4'
};

let pool = null;

async function conectarMySQL() {
    try {
        pool = mysql.createPool(mysqlConfig);
        // Prueba de conexion
        const conexion = await pool.getConnection();
        console.log('Conexion a MySQL establecida correctamente');
        conexion.release();
        return true;
    } catch (error) {
        console.error('Error al conectar con MySQL:', error.message);
        pool = null;
        return false;
    }
}

// Middleware que verifica que MySQL este disponible antes de operar
function requireMySQL(req, res, next) {
    if (!pool) {
        return res.status(503).json({
            ok: false,
            error: 'Base de datos no disponible en este momento'
        });
    }
    next();
}

// =====================================================================
// ESTADISTICAS DEL SERVIDOR (en memoria)
// =====================================================================
const stats = {
    startTime: Date.now(),
    totalRequests: 0,
    landingVisits: 0,
    adminVisits: 0,
    apiConsejoHits: 0,
    apiConsejosHits: 0,
    apiEstadoHits: 0,
    apiStatsHits: 0,
    apiVeredictoHits: 0,
    apiScanHits: 0,
    apiSugerenciaHits: 0,
    apiPerfilHits: 0,
    apiFavoritosHits: 0,
    apiConsumosHits: 0,
    ultimaVisita: null,
    categoriasServidas: {},
    veredictosGenerados: { VERDE: 0, AMARILLO: 0, ROJO: 0 },
    productosMasEscaneados: {},
    ultimosVeredictos: [],
    sugerencias: []
};

app.use((req, res, next) => {
    stats.totalRequests++;
    stats.ultimaVisita = new Date().toISOString();
    if (req.path === '/') stats.landingVisits++;
    else if (req.path === '/admin' || req.path === '/admin.html') stats.adminVisits++;
    else if (req.path === '/api/consejo-del-dia') stats.apiConsejoHits++;
    else if (req.path === '/api/consejos') stats.apiConsejosHits++;
    else if (req.path === '/api/estado') stats.apiEstadoHits++;
    else if (req.path === '/api/admin/stats') stats.apiStatsHits++;
    else if (req.path === '/api/veredicto') stats.apiVeredictoHits++;
    else if (req.path === '/api/scan') stats.apiScanHits++;
    else if (req.path === '/api/sugerencia') stats.apiSugerenciaHits++;
    else if (req.path.startsWith('/api/perfil')) stats.apiPerfilHits++;
    else if (req.path.startsWith('/api/favoritos')) stats.apiFavoritosHits++;
    else if (req.path.startsWith('/api/consumos')) stats.apiConsumosHits++;
    next();
});

// =====================================================================
// SITIO INFORMATIVO PUBLICO
// =====================================================================

// Consejos nutricionales (estaticos, en memoria)
const consejos = [
    { categoria: 'Hidratación', titulo: 'Bebe suficiente agua', consejo: 'Al menos 8 vasos de agua al día. Tu cuerpo está compuesto en un 60% de agua y todos tus órganos la necesitan para funcionar correctamente.', fuente: 'OMS' },
    { categoria: 'Alimentación', titulo: 'Frutas y verduras', consejo: 'Consume al menos 5 porciones de frutas y verduras al día. Aportan fibra, vitaminas y minerales esenciales.', fuente: 'OMS · Guidelines 2020' },
    { categoria: 'Azúcar', titulo: 'Modera el azúcar añadido', consejo: 'Limita el azúcar añadido a menos de 25 g diarios (6 cucharaditas). Los productos "sin azúcar añadido" también pueden tener azúcar natural.', fuente: 'OMS' },
    { categoria: 'Sodio', titulo: 'Cuida tu sal', consejo: 'Reduce la sal a menos de 5 g diarios (una cucharadita). Los productos procesados aportan el 70% del sodio de tu dieta.', fuente: 'OMS' },
    { categoria: 'Fibra', titulo: 'Elige granos integrales', consejo: 'El pan, arroz y pasta integrales tienen más fibra que sus versiones refinadas. La fibra ayuda a controlar el azúcar en sangre.', fuente: 'MINSA Perú' },
    { categoria: 'Grasas', titulo: 'Grasas saludables', consejo: 'Elige aceite de oliva, palta, frutos secos y pescado. Evita las grasas trans presentes en bollería industrial y comida rápida.', fuente: 'American Heart Association' },
    { categoria: 'Proteínas', titulo: 'Proteínas vegetales', consejo: 'Las legumbres (lentejas, garbanzos, frijoles) son proteína accesible, económica y sin grasa saturada. Inclúyelas al menos 3 veces por semana.', fuente: 'FAO' },
    { categoria: 'Diabetes', titulo: 'Control glucémico', consejo: 'Distribuye la ingesta de carbohidratos a lo largo del día. Combínalos siempre con proteína y fibra para reducir picos de glucosa.', fuente: 'Asociación Americana de Diabetes' },
    { categoria: 'Hipertensión', titulo: 'Aliados naturales', consejo: 'El potasio del plátano y la palta ayuda a equilibrar los efectos del sodio. La dieta DASH ha demostrado reducir la presión arterial.', fuente: 'NIH' },
    { categoria: 'Hábitos', titulo: 'Come despacio', consejo: 'Mastica bien y come sin distracciones. Tu cerebro tarda unos 20 minutos en registrar la saciedad — comer despacio previene el sobrepeso.', fuente: 'Harvard T.H. Chan School' },
    { categoria: 'Bebidas', titulo: 'Cuidado con lo líquido', consejo: 'Una lata de bebida azucarada aporta más azúcar que el máximo diario recomendado. El agua siempre es la mejor opción.', fuente: 'OMS' },
    { categoria: 'Frutos secos', titulo: 'Un puñado al día', consejo: 'Almendras, nueces y pistachos aportan grasas buenas, proteína y fibra. Elige los naturales, sin sal ni azúcar añadida.', fuente: 'Estudio PREDIMED' },
    { categoria: 'Etiquetas', titulo: 'Aprende a leerlas', consejo: 'Fíjate en la cantidad por 100 g (no por porción, que puede ser engañosa). Un producto es alto en azúcar si supera los 15 g / 100 g.', fuente: 'Nutri-Score' },
    { categoria: 'Colesterol', titulo: 'Grasas saturadas', consejo: 'Modera las grasas saturadas (embutidos, mantequilla, quesos curados). Sustituye por aceite de oliva y pescado azul.', fuente: 'Fundación Española del Corazón' },
    { categoria: 'Celiaquía', titulo: 'Lee cada etiqueta', consejo: 'El gluten puede aparecer en salsas, embutidos y snacks aparentemente seguros. Busca siempre el sello "sin gluten" certificado.', fuente: 'FACE' },
    { categoria: 'Peso', titulo: 'Porciones conscientes', consejo: 'Aunque el alimento sea saludable, las cantidades importan. Un puñado de frutos secos es ideal; medio plato puede ser demasiado.', fuente: 'MINSA Perú' },
    { categoria: 'Anemia', titulo: 'Hierro y vitamina C', consejo: 'Combina alimentos ricos en hierro (lentejas, espinacas) con vitamina C (limón, naranja) para mejorar su absorción.', fuente: 'OMS' },
    { categoria: 'Embarazo', titulo: 'Ácido fólico', consejo: 'Durante el embarazo, el ácido fólico es clave. Está en espinacas, lentejas, palta y suplementos recetados por tu médico.', fuente: 'OMS' },
    { categoria: 'Actividad', titulo: 'Muévete a diario', consejo: 'Al menos 150 minutos de actividad moderada por semana. Caminar rápido cuenta y complementa cualquier plan de alimentación.', fuente: 'OMS' },
    { categoria: 'Alergias', titulo: 'Precaución con nuevos productos', consejo: 'Si tienes alergias alimentarias, revisa la etiqueta de cada producto nuevo — las fórmulas cambian y los ingredientes también.', fuente: 'AAAAI' }
];

function getConsejoActual() {
    const inicioAnio = new Date(new Date().getFullYear(), 0, 0);
    const diaAnio = Math.floor((Date.now() - inicioAnio.getTime()) / (1000 * 60 * 60 * 24));
    return consejos[diaAnio % consejos.length];
}

app.get('/api/consejo-del-dia', (req, res) => {
    const consejo = getConsejoActual();
    stats.categoriasServidas[consejo.categoria] =
        (stats.categoriasServidas[consejo.categoria] || 0) + 1;
    res.json(consejo);
});

app.get('/api/consejos', (req, res) => {
    res.json({ total: consejos.length, consejos });
});

app.get('/api/estado', (req, res) => {
    res.json({
        servicio: 'NutriAlerta Backend',
        version: '1.1.0',
        estado: 'ok',
        mysql: pool ? 'conectado' : 'desconectado',
        totalConsejos: consejos.length,
        uptime: formatUptime(Math.floor((Date.now() - stats.startTime) / 1000)),
        timestamp: new Date().toISOString()
    });
});

// =====================================================================
// ENDPOINTS DE ESTADISTICA / TELEMETRIA
// =====================================================================

app.post('/api/veredicto', (req, res) => {
    const body = req.body || {};
    const color = body.color;
    const producto = body.producto;
    const categoria = body.categoria;

    if (!color || !['VERDE', 'AMARILLO', 'ROJO'].includes(color)) {
        return res.status(400).json({
            ok: false,
            error: 'Color de veredicto invalido. Debe ser VERDE, AMARILLO o ROJO.'
        });
    }

    stats.veredictosGenerados[color] = (stats.veredictosGenerados[color] || 0) + 1;

    if (producto && typeof producto === 'string' && producto.trim()) {
        const nombreProducto = producto.trim();
        stats.productosMasEscaneados[nombreProducto] =
            (stats.productosMasEscaneados[nombreProducto] || 0) + 1;
    }

    stats.ultimosVeredictos.unshift({
        color,
        producto: producto || null,
        categoria: categoria || null,
        timestamp: new Date().toISOString()
    });
    if (stats.ultimosVeredictos.length > 10) {
        stats.ultimosVeredictos = stats.ultimosVeredictos.slice(0, 10);
    }

    res.json({ ok: true, mensaje: 'Veredicto registrado correctamente' });
});

app.post('/api/scan', (req, res) => {
    const body = req.body || {};
    const nombre = body.nombre;

    if (nombre && typeof nombre === 'string' && nombre.trim()) {
        const nombreProducto = nombre.trim();
        stats.productosMasEscaneados[nombreProducto] =
            (stats.productosMasEscaneados[nombreProducto] || 0) + 1;
    }

    res.json({ ok: true, mensaje: 'Escaneo registrado' });
});

app.post('/api/sugerencia', (req, res) => {
    const body = req.body || {};
    const mensaje = body.mensaje;
    const usuario = body.usuario;
    const correo = body.correo;

    if (!mensaje || typeof mensaje !== 'string' || !mensaje.trim()) {
        return res.status(400).json({
            ok: false,
            error: 'El mensaje de sugerencia es obligatorio.'
        });
    }

    stats.sugerencias.unshift({
        mensaje: mensaje.trim().slice(0, 500),
        usuario: (usuario && typeof usuario === 'string') ? usuario.trim().slice(0, 80) : null,
        correo: (correo && typeof correo === 'string') ? correo.trim().slice(0, 120) : null,
        timestamp: new Date().toISOString()
    });
    if (stats.sugerencias.length > 50) {
        stats.sugerencias = stats.sugerencias.slice(0, 50);
    }

    res.json({ ok: true, mensaje: 'Sugerencia recibida, gracias por tu aporte' });
});

// =====================================================================
// ENDPOINTS DE PERFIL DE USUARIO (MySQL)
// =====================================================================

// Helper: obtiene el id interno de usuario a partir del firebase_uid
async function obtenerIdUsuario(firebaseUid) {
    const [rows] = await pool.query(
        'SELECT id FROM usuarios WHERE firebase_uid = ?',
        [firebaseUid]
    );
    return rows.length > 0 ? rows[0].id : null;
}

// POST /api/perfil - Crear o actualizar perfil completo (upsert)
app.post('/api/perfil', requireMySQL, async (req, res) => {
    const conexion = await pool.getConnection();
    try {
        const body = req.body || {};
        const {
            firebase_uid, nombre, email, fecha_nacimiento, sexo,
            peso_kg, altura_cm, dieta,
            condiciones = [], alergias = [], preferencias = []
        } = body;

        if (!firebase_uid || !nombre || !email) {
            return res.status(400).json({
                ok: false,
                error: 'firebase_uid, nombre y email son obligatorios'
            });
        }

        await conexion.beginTransaction();

        // Upsert del usuario
        const [resultUsuario] = await conexion.query(
            `INSERT INTO usuarios
                (firebase_uid, nombre, email, fecha_nacimiento, sexo, peso_kg, altura_cm, dieta)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?)
             ON DUPLICATE KEY UPDATE
                nombre = VALUES(nombre),
                email = VALUES(email),
                fecha_nacimiento = VALUES(fecha_nacimiento),
                sexo = VALUES(sexo),
                peso_kg = VALUES(peso_kg),
                altura_cm = VALUES(altura_cm),
                dieta = VALUES(dieta)`,
            [firebase_uid, nombre, email, fecha_nacimiento || null, sexo || null,
             peso_kg || null, altura_cm || null, dieta || 'normal']
        );

        // Obtener el id del usuario (recien insertado o existente)
        const [filas] = await conexion.query(
            'SELECT id FROM usuarios WHERE firebase_uid = ?',
            [firebase_uid]
        );
        const usuarioId = filas[0].id;

        // Reemplazar condiciones, alergias y preferencias
        await conexion.query('DELETE FROM condiciones_usuario WHERE usuario_id = ?', [usuarioId]);
        await conexion.query('DELETE FROM alergias_usuario WHERE usuario_id = ?', [usuarioId]);
        await conexion.query('DELETE FROM preferencias_usuario WHERE usuario_id = ?', [usuarioId]);

        for (const cond of condiciones) {
            if (cond && cond.trim()) {
                await conexion.query(
                    'INSERT INTO condiciones_usuario (usuario_id, condicion) VALUES (?, ?)',
                    [usuarioId, cond.trim()]
                );
            }
        }

        for (const alg of alergias) {
            if (alg && alg.trim()) {
                await conexion.query(
                    'INSERT INTO alergias_usuario (usuario_id, alergia) VALUES (?, ?)',
                    [usuarioId, alg.trim()]
                );
            }
        }

        for (const pref of preferencias) {
            if (pref && pref.trim()) {
                await conexion.query(
                    'INSERT INTO preferencias_usuario (usuario_id, preferencia) VALUES (?, ?)',
                    [usuarioId, pref.trim()]
                );
            }
        }

        await conexion.commit();

        res.json({
            ok: true,
            usuario_id: usuarioId,
            mensaje: 'Perfil guardado correctamente'
        });
    } catch (error) {
        await conexion.rollback();
        console.error('Error al guardar perfil:', error);
        res.status(500).json({ ok: false, error: 'Error al guardar el perfil' });
    } finally {
        conexion.release();
    }
});

// GET /api/perfil/:uid - Obtener perfil completo por firebase_uid
app.get('/api/perfil/:uid', requireMySQL, async (req, res) => {
    try {
        const firebaseUid = req.params.uid;
        const [rows] = await pool.query(
            'SELECT * FROM perfil_completo_usuario WHERE firebase_uid = ?',
            [firebaseUid]
        );

        if (rows.length === 0) {
            return res.status(404).json({ ok: false, error: 'Usuario no encontrado' });
        }

        const perfil = rows[0];
        // Convertir strings CSV en arrays
        perfil.condiciones = perfil.condiciones ? perfil.condiciones.split(',') : [];
        perfil.alergias = perfil.alergias ? perfil.alergias.split(',') : [];
        perfil.preferencias = perfil.preferencias ? perfil.preferencias.split(',') : [];

        res.json({ ok: true, perfil });
    } catch (error) {
        console.error('Error al obtener perfil:', error);
        res.status(500).json({ ok: false, error: 'Error al obtener el perfil' });
    }
});

// PUT /api/perfil/:uid - Actualizar campos especificos del perfil
app.put('/api/perfil/:uid', requireMySQL, async (req, res) => {
    try {
        const firebaseUid = req.params.uid;
        const body = req.body || {};
        const camposPermitidos = ['nombre', 'email', 'fecha_nacimiento', 'sexo',
                                    'peso_kg', 'altura_cm', 'dieta'];
        const sets = [];
        const valores = [];

        for (const campo of camposPermitidos) {
            if (body[campo] !== undefined) {
                sets.push(`${campo} = ?`);
                valores.push(body[campo]);
            }
        }

        if (sets.length === 0) {
            return res.status(400).json({ ok: false, error: 'No hay campos para actualizar' });
        }

        valores.push(firebaseUid);
        const [result] = await pool.query(
            `UPDATE usuarios SET ${sets.join(', ')} WHERE firebase_uid = ?`,
            valores
        );

        if (result.affectedRows === 0) {
            return res.status(404).json({ ok: false, error: 'Usuario no encontrado' });
        }

        res.json({ ok: true, mensaje: 'Perfil actualizado' });
    } catch (error) {
        console.error('Error al actualizar perfil:', error);
        res.status(500).json({ ok: false, error: 'Error al actualizar el perfil' });
    }
});

// =====================================================================
// ENDPOINTS DE FAVORITOS (MySQL)
// =====================================================================

// GET /api/favoritos/:uid - Listar favoritos del usuario
app.get('/api/favoritos/:uid', requireMySQL, async (req, res) => {
    try {
        const firebaseUid = req.params.uid;
        const usuarioId = await obtenerIdUsuario(firebaseUid);

        if (!usuarioId) {
            return res.status(404).json({ ok: false, error: 'Usuario no encontrado' });
        }

        const [rows] = await pool.query(
            `SELECT id, codigo_barras, nombre_producto, marca, imagen_url, nutriscore, fecha_agregado
             FROM favoritos WHERE usuario_id = ?
             ORDER BY fecha_agregado DESC`,
            [usuarioId]
        );

        res.json({ ok: true, total: rows.length, favoritos: rows });
    } catch (error) {
        console.error('Error al listar favoritos:', error);
        res.status(500).json({ ok: false, error: 'Error al listar favoritos' });
    }
});

// POST /api/favoritos/:uid - Agregar un favorito
app.post('/api/favoritos/:uid', requireMySQL, async (req, res) => {
    try {
        const firebaseUid = req.params.uid;
        const body = req.body || {};
        const { codigo_barras, nombre_producto, marca, imagen_url, nutriscore } = body;

        if (!codigo_barras) {
            return res.status(400).json({ ok: false, error: 'codigo_barras es obligatorio' });
        }

        const usuarioId = await obtenerIdUsuario(firebaseUid);
        if (!usuarioId) {
            return res.status(404).json({ ok: false, error: 'Usuario no encontrado' });
        }

        await pool.query(
            `INSERT INTO favoritos
                (usuario_id, codigo_barras, nombre_producto, marca, imagen_url, nutriscore)
             VALUES (?, ?, ?, ?, ?, ?)
             ON DUPLICATE KEY UPDATE
                nombre_producto = VALUES(nombre_producto),
                marca = VALUES(marca),
                imagen_url = VALUES(imagen_url),
                nutriscore = VALUES(nutriscore)`,
            [usuarioId, codigo_barras, nombre_producto || null,
             marca || null, imagen_url || null, nutriscore || null]
        );

        res.json({ ok: true, mensaje: 'Favorito agregado' });
    } catch (error) {
        console.error('Error al agregar favorito:', error);
        res.status(500).json({ ok: false, error: 'Error al agregar favorito' });
    }
});

// DELETE /api/favoritos/:uid/:codigo - Eliminar un favorito
app.delete('/api/favoritos/:uid/:codigo', requireMySQL, async (req, res) => {
    try {
        const firebaseUid = req.params.uid;
        const codigoBarras = req.params.codigo;

        const usuarioId = await obtenerIdUsuario(firebaseUid);
        if (!usuarioId) {
            return res.status(404).json({ ok: false, error: 'Usuario no encontrado' });
        }

        const [result] = await pool.query(
            'DELETE FROM favoritos WHERE usuario_id = ? AND codigo_barras = ?',
            [usuarioId, codigoBarras]
        );

        if (result.affectedRows === 0) {
            return res.status(404).json({ ok: false, error: 'Favorito no encontrado' });
        }

        res.json({ ok: true, mensaje: 'Favorito eliminado' });
    } catch (error) {
        console.error('Error al eliminar favorito:', error);
        res.status(500).json({ ok: false, error: 'Error al eliminar favorito' });
    }
});

// GET /api/favoritos/:uid/:codigo - Verificar si un producto es favorito
app.get('/api/favoritos/:uid/:codigo', requireMySQL, async (req, res) => {
    try {
        const firebaseUid = req.params.uid;
        const codigoBarras = req.params.codigo;

        const usuarioId = await obtenerIdUsuario(firebaseUid);
        if (!usuarioId) {
            return res.json({ ok: true, esFavorito: false });
        }

        const [rows] = await pool.query(
            'SELECT id FROM favoritos WHERE usuario_id = ? AND codigo_barras = ?',
            [usuarioId, codigoBarras]
        );

        res.json({ ok: true, esFavorito: rows.length > 0 });
    } catch (error) {
        console.error('Error al verificar favorito:', error);
        res.status(500).json({ ok: false, error: 'Error al verificar favorito' });
    }
});

// =====================================================================
// ENDPOINTS DE CONSUMOS / HISTORIAL (MySQL)
// =====================================================================

// GET /api/consumos/:uid - Listar historial de consumos
app.get('/api/consumos/:uid', requireMySQL, async (req, res) => {
    try {
        const firebaseUid = req.params.uid;
        const limit = Math.min(parseInt(req.query.limit || '100', 10), 500);
        const offset = parseInt(req.query.offset || '0', 10);

        const usuarioId = await obtenerIdUsuario(firebaseUid);
        if (!usuarioId) {
            return res.status(404).json({ ok: false, error: 'Usuario no encontrado' });
        }

        const [rows] = await pool.query(
            `SELECT id, codigo_barras, nombre_producto, marca, imagen_url,
                    azucar_100g, sodio_100g, grasa_sat_100g, calorias_100g,
                    veredicto_color, fecha_consulta
             FROM consumos WHERE usuario_id = ?
             ORDER BY fecha_consulta DESC
             LIMIT ? OFFSET ?`,
            [usuarioId, limit, offset]
        );

        res.json({ ok: true, total: rows.length, consumos: rows });
    } catch (error) {
        console.error('Error al listar consumos:', error);
        res.status(500).json({ ok: false, error: 'Error al listar consumos' });
    }
});

// POST /api/consumos/:uid - Registrar un nuevo consumo en el historial
app.post('/api/consumos/:uid', requireMySQL, async (req, res) => {
    try {
        const firebaseUid = req.params.uid;
        const body = req.body || {};
        const {
            codigo_barras, nombre_producto, marca, imagen_url,
            azucar_100g, sodio_100g, grasa_sat_100g, calorias_100g,
            veredicto_color, fecha_consulta
        } = body;

        const usuarioId = await obtenerIdUsuario(firebaseUid);
        if (!usuarioId) {
            return res.status(404).json({ ok: false, error: 'Usuario no encontrado' });
        }

        // Si el cliente envio fecha_consulta la usamos; si no, MySQL usa NOW()
        const fechaFinal = fecha_consulta ? new Date(fecha_consulta) : new Date();

        const [result] = await pool.query(
            `INSERT INTO consumos
                (usuario_id, codigo_barras, nombre_producto, marca, imagen_url,
                 azucar_100g, sodio_100g, grasa_sat_100g, calorias_100g,
                 veredicto_color, fecha_consulta)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
            [usuarioId, codigo_barras || null, nombre_producto || null,
             marca || null, imagen_url || null,
             azucar_100g || null, sodio_100g || null,
             grasa_sat_100g || null, calorias_100g || null,
             veredicto_color || null, fechaFinal]
        );

        res.json({ ok: true, consumo_id: result.insertId, mensaje: 'Consumo registrado' });
    } catch (error) {
        console.error('Error al registrar consumo:', error);
        res.status(500).json({ ok: false, error: 'Error al registrar consumo' });
    }
});

// GET /api/consumos/:uid/estadisticas - Estadisticas agregadas de los ultimos N dias
app.get('/api/consumos/:uid/estadisticas', requireMySQL, async (req, res) => {
    try {
        const firebaseUid = req.params.uid;
        const dias = Math.min(parseInt(req.query.dias || '7', 10), 90);

        const usuarioId = await obtenerIdUsuario(firebaseUid);
        if (!usuarioId) {
            return res.status(404).json({ ok: false, error: 'Usuario no encontrado' });
        }

        // Totales y promedios de nutrimentos
        const [totales] = await pool.query(
            `SELECT
                COUNT(*) AS total_consultas,
                COALESCE(AVG(azucar_100g), 0) AS promedio_azucar,
                COALESCE(AVG(sodio_100g), 0) AS promedio_sodio,
                COALESCE(AVG(grasa_sat_100g), 0) AS promedio_grasa,
                COALESCE(AVG(calorias_100g), 0) AS promedio_calorias,
                COALESCE(SUM(azucar_100g), 0) AS total_azucar,
                COALESCE(SUM(sodio_100g), 0) AS total_sodio,
                COALESCE(SUM(grasa_sat_100g), 0) AS total_grasa,
                COALESCE(SUM(calorias_100g), 0) AS total_calorias
             FROM consumos
             WHERE usuario_id = ?
               AND fecha_consulta >= DATE_SUB(NOW(), INTERVAL ? DAY)`,
            [usuarioId, dias]
        );

        // Conteo por veredicto
        const [porVeredicto] = await pool.query(
            `SELECT veredicto_color AS color, COUNT(*) AS total
             FROM consumos
             WHERE usuario_id = ?
               AND fecha_consulta >= DATE_SUB(NOW(), INTERVAL ? DAY)
               AND veredicto_color IS NOT NULL
             GROUP BY veredicto_color`,
            [usuarioId, dias]
        );

        // Consumos por dia (para grafico semanal)
        const [porDia] = await pool.query(
            `SELECT
                DATE(fecha_consulta) AS fecha,
                COUNT(*) AS total,
                COALESCE(SUM(azucar_100g), 0) AS azucar,
                COALESCE(SUM(sodio_100g), 0) AS sodio,
                COALESCE(SUM(calorias_100g), 0) AS calorias
             FROM consumos
             WHERE usuario_id = ?
               AND fecha_consulta >= DATE_SUB(NOW(), INTERVAL ? DAY)
             GROUP BY DATE(fecha_consulta)
             ORDER BY fecha ASC`,
            [usuarioId, dias]
        );

        res.json({
            ok: true,
            dias,
            totales: totales[0],
            porVeredicto,
            porDia
        });
    } catch (error) {
        console.error('Error al calcular estadisticas:', error);
        res.status(500).json({ ok: false, error: 'Error al calcular estadisticas' });
    }
});

// =====================================================================
// PANEL ADMINISTRATIVO (PROTEGIDO)
// =====================================================================

const ADMIN_USER = 'admin';
const ADMIN_PASS = 'nutrialerta2026';

const activeTokens = new Set();
const TOKEN_LIFETIME_MS = 60 * 60 * 1000; // 1 hora

function generateToken() {
    return crypto.randomBytes(32).toString('hex');
}

function parseCookies(cookieHeader) {
    const cookies = {};
    if (!cookieHeader) return cookies;
    cookieHeader.split(';').forEach(cookie => {
        const [name, ...rest] = cookie.split('=');
        if (name) cookies[name.trim()] = rest.join('=').trim();
    });
    return cookies;
}

function requireAdminAuth(req, res, next) {
    const cookies = parseCookies(req.headers.cookie);
    const token = cookies.admin_token;
    if (token && activeTokens.has(token)) {
        return next();
    }

    const auth = req.headers.authorization;
    if (auth && auth.startsWith('Basic ')) {
        try {
            const encoded = auth.split(' ')[1];
            const decoded = Buffer.from(encoded, 'base64').toString();
            const idx = decoded.indexOf(':');
            const user = decoded.slice(0, idx);
            const pass = decoded.slice(idx + 1);
            if (user === ADMIN_USER && pass === ADMIN_PASS) {
                return next();
            }
        } catch (e) {}
    }

    if (req.accepts('html')) {
        return res.redirect('/login');
    }
    return res.status(401).json({ ok: false, error: 'No autorizado' });
}

app.get('/login', (req, res) => {
    res.sendFile(path.join(__dirname, 'login.html'));
});

app.post('/api/login', (req, res) => {
    const body = req.body || {};
    const usuario = body.usuario;
    const clave = body.clave;

    if (usuario === ADMIN_USER && clave === ADMIN_PASS) {
        const token = generateToken();
        activeTokens.add(token);
        setTimeout(() => activeTokens.delete(token), TOKEN_LIFETIME_MS);
        res.cookie('admin_token', token, {
            httpOnly: true,
            sameSite: 'Strict',
            maxAge: TOKEN_LIFETIME_MS
        });
        return res.json({ ok: true, mensaje: 'Acceso concedido' });
    }
    return res.status(401).json({ ok: false, error: 'Usuario o clave incorrectos' });
});

app.post('/api/logout', (req, res) => {
    const cookies = parseCookies(req.headers.cookie);
    const token = cookies.admin_token;
    if (token) {
        activeTokens.delete(token);
    }
    res.clearCookie('admin_token');
    res.json({ ok: true });
});

app.get('/admin', requireAdminAuth, (req, res) => {
    res.sendFile(path.join(__dirname, 'admin.html'));
});

app.get('/admin.html', requireAdminAuth, (req, res) => {
    res.sendFile(path.join(__dirname, 'admin.html'));
});

// Panel CRUD para gestion visual de MySQL
app.get('/crud', requireAdminAuth, (req, res) => {
    res.sendFile(path.join(__dirname, 'crud.html'));
});

app.get('/crud.html', requireAdminAuth, (req, res) => {
    res.sendFile(path.join(__dirname, 'crud.html'));
});

// =====================================================================
// ENDPOINTS ADMIN CRUD (protegidos)
// =====================================================================

// GET /api/admin/usuarios - listar todos los usuarios
app.get('/api/admin/usuarios', requireAdminAuth, requireMySQL, async (req, res) => {
    try {
        const [rows] = await pool.query(
            `SELECT u.id, u.firebase_uid, u.nombre, u.email, u.sexo,
                    u.peso_kg, u.altura_cm, u.dieta, u.fecha_registro,
                    (SELECT COUNT(*) FROM consumos c WHERE c.usuario_id = u.id) AS total_consumos,
                    (SELECT COUNT(*) FROM favoritos f WHERE f.usuario_id = u.id) AS total_favoritos,
                    (SELECT COUNT(*) FROM condiciones_usuario cu WHERE cu.usuario_id = u.id) AS total_condiciones
             FROM usuarios u
             ORDER BY u.fecha_registro DESC`
        );
        res.json({ ok: true, total: rows.length, usuarios: rows });
    } catch (error) {
        console.error('Error listar usuarios admin:', error);
        res.status(500).json({ ok: false, error: error.message });
    }
});

// GET /api/admin/usuarios/:id - detalle completo de un usuario
app.get('/api/admin/usuarios/:id', requireAdminAuth, requireMySQL, async (req, res) => {
    try {
        const id = parseInt(req.params.id, 10);

        const [usuarios] = await pool.query('SELECT * FROM usuarios WHERE id = ?', [id]);
        if (usuarios.length === 0) {
            return res.status(404).json({ ok: false, error: 'Usuario no encontrado' });
        }

        const [condiciones] = await pool.query(
            'SELECT id, condicion FROM condiciones_usuario WHERE usuario_id = ?', [id]);
        const [alergias] = await pool.query(
            'SELECT id, alergia FROM alergias_usuario WHERE usuario_id = ?', [id]);
        const [preferencias] = await pool.query(
            'SELECT id, preferencia FROM preferencias_usuario WHERE usuario_id = ?', [id]);
        const [favoritos] = await pool.query(
            `SELECT id, codigo_barras, nombre_producto, marca, nutriscore, fecha_agregado
             FROM favoritos WHERE usuario_id = ? ORDER BY fecha_agregado DESC LIMIT 20`, [id]);
        const [consumos] = await pool.query(
            `SELECT id, codigo_barras, nombre_producto, marca, veredicto_color, fecha_consulta
             FROM consumos WHERE usuario_id = ? ORDER BY fecha_consulta DESC LIMIT 20`, [id]);

        res.json({
            ok: true,
            usuario: usuarios[0],
            condiciones,
            alergias,
            preferencias,
            favoritos,
            consumos
        });
    } catch (error) {
        console.error('Error detalle usuario admin:', error);
        res.status(500).json({ ok: false, error: error.message });
    }
});

// PUT /api/admin/usuarios/:id - actualizar campos de un usuario
app.put('/api/admin/usuarios/:id', requireAdminAuth, requireMySQL, async (req, res) => {
    try {
        const id = parseInt(req.params.id, 10);
        const body = req.body || {};
        const campos = ['nombre', 'email', 'sexo', 'peso_kg', 'altura_cm', 'dieta'];
        const sets = [];
        const valores = [];
        for (const c of campos) {
            if (body[c] !== undefined) {
                sets.push(`${c} = ?`);
                valores.push(body[c]);
            }
        }
        if (sets.length === 0) {
            return res.status(400).json({ ok: false, error: 'Nada para actualizar' });
        }
        valores.push(id);
        const [result] = await pool.query(
            `UPDATE usuarios SET ${sets.join(', ')} WHERE id = ?`, valores);
        if (result.affectedRows === 0) {
            return res.status(404).json({ ok: false, error: 'Usuario no encontrado' });
        }
        res.json({ ok: true, mensaje: 'Usuario actualizado' });
    } catch (error) {
        console.error('Error actualizar usuario admin:', error);
        res.status(500).json({ ok: false, error: error.message });
    }
});

// DELETE /api/admin/usuarios/:id - elimina un usuario y todas sus relaciones (CASCADE)
app.delete('/api/admin/usuarios/:id', requireAdminAuth, requireMySQL, async (req, res) => {
    try {
        const id = parseInt(req.params.id, 10);
        const [result] = await pool.query('DELETE FROM usuarios WHERE id = ?', [id]);
        if (result.affectedRows === 0) {
            return res.status(404).json({ ok: false, error: 'Usuario no encontrado' });
        }
        res.json({ ok: true, mensaje: 'Usuario eliminado (junto con sus datos relacionados)' });
    } catch (error) {
        console.error('Error eliminar usuario admin:', error);
        res.status(500).json({ ok: false, error: error.message });
    }
});

// GET /api/admin/favoritos - todos los favoritos con nombre del usuario (JOIN)
app.get('/api/admin/favoritos', requireAdminAuth, requireMySQL, async (req, res) => {
    try {
        const [rows] = await pool.query(
            `SELECT f.id, f.codigo_barras, f.nombre_producto, f.marca,
                    f.nutriscore, f.fecha_agregado,
                    u.id AS usuario_id, u.nombre AS usuario_nombre, u.email AS usuario_email
             FROM favoritos f
             INNER JOIN usuarios u ON u.id = f.usuario_id
             ORDER BY f.fecha_agregado DESC
             LIMIT 200`
        );
        res.json({ ok: true, total: rows.length, favoritos: rows });
    } catch (error) {
        console.error('Error listar favoritos admin:', error);
        res.status(500).json({ ok: false, error: error.message });
    }
});

// DELETE /api/admin/favoritos/:id - elimina un favorito
app.delete('/api/admin/favoritos/:id', requireAdminAuth, requireMySQL, async (req, res) => {
    try {
        const id = parseInt(req.params.id, 10);
        const [result] = await pool.query('DELETE FROM favoritos WHERE id = ?', [id]);
        if (result.affectedRows === 0) {
            return res.status(404).json({ ok: false, error: 'Favorito no encontrado' });
        }
        res.json({ ok: true, mensaje: 'Favorito eliminado' });
    } catch (error) {
        console.error('Error eliminar favorito admin:', error);
        res.status(500).json({ ok: false, error: error.message });
    }
});

// GET /api/admin/consumos - todos los consumos con nombre del usuario (JOIN + paginacion)
app.get('/api/admin/consumos', requireAdminAuth, requireMySQL, async (req, res) => {
    try {
        const limit = Math.min(parseInt(req.query.limit || '100', 10), 500);
        const offset = parseInt(req.query.offset || '0', 10);

        const [rows] = await pool.query(
            `SELECT c.id, c.codigo_barras, c.nombre_producto, c.marca,
                    c.azucar_100g, c.sodio_100g, c.grasa_sat_100g, c.calorias_100g,
                    c.veredicto_color, c.fecha_consulta,
                    u.id AS usuario_id, u.nombre AS usuario_nombre
             FROM consumos c
             INNER JOIN usuarios u ON u.id = c.usuario_id
             ORDER BY c.fecha_consulta DESC
             LIMIT ? OFFSET ?`,
            [limit, offset]
        );
        const [totalRows] = await pool.query('SELECT COUNT(*) AS total FROM consumos');
        res.json({ ok: true, total: rows.length, totalGeneral: totalRows[0].total, consumos: rows });
    } catch (error) {
        console.error('Error listar consumos admin:', error);
        res.status(500).json({ ok: false, error: error.message });
    }
});

// DELETE /api/admin/consumos/:id - elimina un consumo
app.delete('/api/admin/consumos/:id', requireAdminAuth, requireMySQL, async (req, res) => {
    try {
        const id = parseInt(req.params.id, 10);
        const [result] = await pool.query('DELETE FROM consumos WHERE id = ?', [id]);
        if (result.affectedRows === 0) {
            return res.status(404).json({ ok: false, error: 'Consumo no encontrado' });
        }
        res.json({ ok: true, mensaje: 'Consumo eliminado' });
    } catch (error) {
        console.error('Error eliminar consumo admin:', error);
        res.status(500).json({ ok: false, error: error.message });
    }
});

app.get('/api/admin/stats', requireAdminAuth, async (req, res) => {
    const uptimeSegundos = Math.floor((Date.now() - stats.startTime) / 1000);

    const productosMasEscaneadosArray = Object.entries(stats.productosMasEscaneados)
        .sort((a, b) => b[1] - a[1])
        .slice(0, 5)
        .map(([nombre, count]) => ({ nombre, count }));

    const totalVeredictos = stats.veredictosGenerados.VERDE
        + stats.veredictosGenerados.AMARILLO
        + stats.veredictosGenerados.ROJO;

    // Metricas de MySQL (si esta conectado)
    let metricasMySQL = null;
    if (pool) {
        try {
            const [usuariosCount] = await pool.query('SELECT COUNT(*) AS total FROM usuarios');
            const [consumosCount] = await pool.query('SELECT COUNT(*) AS total FROM consumos');
            const [favoritosCount] = await pool.query('SELECT COUNT(*) AS total FROM favoritos');
            metricasMySQL = {
                totalUsuarios: usuariosCount[0].total,
                totalConsumos: consumosCount[0].total,
                totalFavoritos: favoritosCount[0].total
            };
        } catch (e) {
            metricasMySQL = { error: e.message };
        }
    }

    res.json({
        uptime: {
            segundos: uptimeSegundos,
            legible: formatUptime(uptimeSegundos)
        },
        totalRequests: stats.totalRequests,
        landingVisits: stats.landingVisits,
        adminVisits: stats.adminVisits,
        endpointHits: {
            '/api/consejo-del-dia': stats.apiConsejoHits,
            '/api/consejos': stats.apiConsejosHits,
            '/api/estado': stats.apiEstadoHits,
            '/api/admin/stats': stats.apiStatsHits,
            '/api/veredicto': stats.apiVeredictoHits,
            '/api/scan': stats.apiScanHits,
            '/api/sugerencia': stats.apiSugerenciaHits,
            '/api/perfil': stats.apiPerfilHits,
            '/api/favoritos': stats.apiFavoritosHits,
            '/api/consumos': stats.apiConsumosHits
        },
        ultimaVisita: stats.ultimaVisita,
        categoriasServidas: stats.categoriasServidas,
        totalConsejosDisponibles: consejos.length,
        servidorIniciado: new Date(stats.startTime).toISOString(),
        veredictosGenerados: stats.veredictosGenerados,
        totalVeredictos,
        productosMasEscaneados: productosMasEscaneadosArray,
        ultimosVeredictos: stats.ultimosVeredictos,
        sugerencias: stats.sugerencias,
        totalSugerencias: stats.sugerencias.length,
        consejoActual: getConsejoActual(),
        mysql: metricasMySQL
    });
});

// =====================================================================
// ARCHIVOS ESTATICOS (al final)
// =====================================================================
app.use(express.static(__dirname, {
    setHeaders: (res, filePath) => {
        if (filePath.endsWith('admin.html') || filePath.endsWith('crud.html')) {
            res.status(403).end();
        }
    }
}));

function formatUptime(segundos) {
    const dias = Math.floor(segundos / 86400);
    const horas = Math.floor((segundos % 86400) / 3600);
    const mins = Math.floor((segundos % 3600) / 60);
    const secs = segundos % 60;
    if (dias > 0) return `${dias}d ${horas}h ${mins}m`;
    if (horas > 0) return `${horas}h ${mins}m`;
    if (mins > 0) return `${mins}m ${secs}s`;
    return `${secs}s`;
}

// =====================================================================
// INICIO DEL SERVIDOR
// =====================================================================
(async () => {
    await conectarMySQL();
    app.listen(PORT, () => {
        console.log(`NutriAlerta backend corriendo en puerto ${PORT}`);
        console.log(`MySQL: ${pool ? 'conectado' : 'desconectado (reintentando en segundo plano)'}`);
    });

    // Reintentar conexion a MySQL en segundo plano si fallo
    if (!pool) {
        const intervalo = setInterval(async () => {
            console.log('Reintentando conexion a MySQL...');
            const conectado = await conectarMySQL();
            if (conectado) {
                console.log('MySQL reconectado exitosamente');
                clearInterval(intervalo);
            }
        }, 10000);
    }
})();
