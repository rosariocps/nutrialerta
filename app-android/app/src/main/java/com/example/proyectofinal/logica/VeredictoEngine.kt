package com.example.proyectofinal.logica

import com.example.proyectofinal.modelos.Producto
import com.example.proyectofinal.modelos.UsuarioPerfil

object VeredictoEngine {

    enum class Color { VERDE, AMARILLO, ROJO }

    data class Veredicto(
        val color: Color,
        val titulo: String,
        val razones: List<String>
    )

    fun evaluar(perfil: UsuarioPerfil, producto: Producto): Veredicto {
        val razonesRojas = mutableListOf<String>()
        val razonesAmarillas = mutableListOf<String>()
        val razonesVerdes = mutableListOf<String>()

        val ingredientesLower = (producto.ingredientsText ?: "").lowercase()
        val nutrimentos = producto.nutriments

        // ========== Alergias declaradas ==========
        perfil.alergias.forEach { alergia ->
            val palabrasClave = mapaAlergiasIngredientes[alergia] ?: emptyList()
            for (palabra in palabrasClave) {
                if (ingredientesLower.contains(palabra)) {
                    razonesRojas.add("Contiene ${etiquetaAlergia(alergia)} — eres alérgico/a")
                    break
                }
            }
        }

        // ========== Celiaquía ==========
        if (perfil.condiciones.contains("celiaquia")) {
            val tieneGluten = listOf("gluten", "trigo", "cebada", "centeno").any { ingredientesLower.contains(it) }
            if (tieneGluten && razonesRojas.none { it.contains("gluten") }) {
                razonesRojas.add("Contiene gluten — eres celíaco/a")
            }
        }

        // ========== Dieta ==========
        when (perfil.dieta) {
            "vegetariano" -> {
                val carne = listOf("carne", "pollo", "cerdo", "res", "ternera", "jamón", "salchicha", "chorizo", "tocino", "atún", "pescado", "salmón", "sardina")
                if (carne.any { ingredientesLower.contains(it) }) {
                    razonesRojas.add("Contiene carne o pescado — sigues dieta vegetariana")
                }
            }
            "vegano" -> {
                val animal = listOf("carne", "pollo", "cerdo", "res", "atún", "pescado", "salmón", "leche", "lácteo", "queso", "yogur", "yogurt", "manteca", "mantequilla", "huevo", "miel", "crema")
                if (animal.any { ingredientesLower.contains(it) }) {
                    razonesRojas.add("Contiene productos de origen animal — sigues dieta vegana")
                }
            }
            "pescatariano" -> {
                val carne = listOf("carne", "pollo", "cerdo", "res", "ternera", "jamón", "chorizo", "salchicha")
                if (carne.any { ingredientesLower.contains(it) }) {
                    razonesRojas.add("Contiene carne — sigues dieta pescatariana")
                }
            }
        }

        // ========== Azúcar ==========
        val azucar = nutrimentos?.sugars100g
        val esDiabetico = perfil.condiciones.any { it.contains("diabetes") }
        val quiereBajoAzucar = perfil.preferencias.contains("bajo_azucar")

        if (azucar != null) {
            when {
                esDiabetico && azucar > 10 -> {
                    razonesRojas.add("Alto en azúcar (${"%.1f".format(azucar)} g/100 g) — riesgoso para tu diabetes")
                }
                esDiabetico && azucar > 5 -> {
                    razonesAmarillas.add("Contiene ${"%.1f".format(azucar)} g de azúcar por 100 g — controla la porción por tu diabetes")
                }
                quiereBajoAzucar && azucar > 10 -> {
                    razonesRojas.add("Alto en azúcar (${"%.1f".format(azucar)} g/100 g) — prefieres bajo azúcar")
                }
                quiereBajoAzucar && azucar > 5 -> {
                    razonesAmarillas.add("Contiene ${"%.1f".format(azucar)} g de azúcar — prefieres bajo azúcar")
                }
                azucar > 22.5 -> {
                    razonesAmarillas.add("Muy alto en azúcar (${"%.1f".format(azucar)} g/100 g)")
                }
            }
        }

        // ========== Sodio / Sal ==========
        val sal = nutrimentos?.salt100g
        val esHipertenso = perfil.condiciones.contains("hipertension") || perfil.condiciones.contains("cardiovascular")
        val quiereBajoSodio = perfil.preferencias.contains("bajo_sodio")

        if (sal != null) {
            when {
                esHipertenso && sal > 1.0 -> {
                    razonesRojas.add("Alto en sal (${"%.2f".format(sal)} g/100 g) — riesgoso para tu hipertensión")
                }
                esHipertenso && sal > 0.3 -> {
                    razonesAmarillas.add("Contiene ${"%.2f".format(sal)} g de sal por 100 g — controla por tu hipertensión")
                }
                quiereBajoSodio && sal > 1.0 -> {
                    razonesRojas.add("Alto en sal (${"%.2f".format(sal)} g/100 g) — prefieres bajo sodio")
                }
                quiereBajoSodio && sal > 0.3 -> {
                    razonesAmarillas.add("Contiene ${"%.2f".format(sal)} g de sal — prefieres bajo sodio")
                }
                sal > 1.5 -> {
                    razonesAmarillas.add("Muy alto en sal (${"%.2f".format(sal)} g/100 g)")
                }
            }
        }

        // ========== Grasas ==========
        val grasa = nutrimentos?.fat100g
        val tieneColesterol = perfil.condiciones.contains("colesterol_alto")
        val quiereBajoGrasa = perfil.preferencias.contains("bajo_grasa")

        if (grasa != null) {
            when {
                tieneColesterol && grasa > 10 -> {
                    razonesRojas.add("Alto en grasas (${"%.1f".format(grasa)} g/100 g) — riesgoso para tu colesterol alto")
                }
                tieneColesterol && grasa > 3 -> {
                    razonesAmarillas.add("Contiene ${"%.1f".format(grasa)} g de grasas — controla por tu colesterol alto")
                }
                quiereBajoGrasa && grasa > 10 -> {
                    razonesRojas.add("Alto en grasas (${"%.1f".format(grasa)} g/100 g) — prefieres bajo grasa")
                }
                quiereBajoGrasa && grasa > 3 -> {
                    razonesAmarillas.add("Contiene ${"%.1f".format(grasa)} g de grasas — prefieres bajo grasa")
                }
                grasa > 17.5 -> {
                    razonesAmarillas.add("Muy alto en grasas (${"%.1f".format(grasa)} g/100 g)")
                }
            }
        }

        // ========== Preferencia sin gluten (sin ser celíaco) ==========
        if (perfil.preferencias.contains("sin_gluten") && !perfil.condiciones.contains("celiaquia")) {
            val tieneGluten = listOf("gluten", "trigo", "cebada", "centeno").any { ingredientesLower.contains(it) }
            if (tieneGluten && razonesRojas.none { it.contains("gluten") }) {
                razonesAmarillas.add("Contiene gluten — prefieres sin gluten")
            }
        }

        // ========== Nutri-Score como factor ==========
        when (producto.nutriscoreGrade?.uppercase()) {
            "A" -> razonesVerdes.add("Nutri-Score A: producto muy saludable")
            "B" -> razonesVerdes.add("Nutri-Score B: producto saludable")
            "D" -> if (razonesRojas.isEmpty()) razonesAmarillas.add("Nutri-Score D: poco recomendable en general")
            "E" -> if (razonesRojas.isEmpty()) razonesAmarillas.add("Nutri-Score E: muy poco recomendable en general")
        }

        // ========== Veredicto final ==========
        return when {
            razonesRojas.isNotEmpty() -> Veredicto(
                color = Color.ROJO,
                titulo = "Evita este producto",
                razones = razonesRojas
            )
            razonesAmarillas.isNotEmpty() -> Veredicto(
                color = Color.AMARILLO,
                titulo = "Consumo moderado",
                razones = razonesAmarillas
            )
            else -> Veredicto(
                color = Color.VERDE,
                titulo = "Apto para ti",
                razones = if (razonesVerdes.isNotEmpty()) razonesVerdes else listOf("No hay alertas según tu perfil")
            )
        }
    }

    private val mapaAlergiasIngredientes = mapOf(
        "gluten" to listOf("gluten", "trigo", "cebada", "centeno"),
        "lacteos" to listOf("leche", "lácteo", "lactosa", "queso", "yogur", "yogurt", "mantequilla", "manteca", "crema"),
        "frutos_secos" to listOf("nuez", "nueces", "almendra", "avellana", "pistacho", "anacardo", "castaña"),
        "mani" to listOf("maní", "cacahuete", "peanut", "cacahuate"),
        "huevo" to listOf("huevo", "clara de huevo", "yema"),
        "mariscos" to listOf("camarón", "gamba", "cangrejo", "langosta", "mejillón", "calamar", "pulpo", "marisco"),
        "pescado" to listOf("pescado", "atún", "salmón", "sardina", "anchoa", "bacalao", "merluza"),
        "soja" to listOf("soja", "soya", "tofu"),
        "sesamo" to listOf("sésamo", "sesame", "ajonjolí"),
        "sulfitos" to listOf("sulfitos", "e220", "e221", "e222", "e223", "e224", "e225", "e226", "e227", "e228")
    )

    private fun etiquetaAlergia(codigo: String): String = when (codigo) {
        "gluten" -> "gluten"
        "lacteos" -> "lácteos"
        "frutos_secos" -> "frutos secos"
        "mani" -> "maní / cacahuete"
        "huevo" -> "huevo"
        "mariscos" -> "mariscos"
        "pescado" -> "pescado"
        "soja" -> "soja"
        "sesamo" -> "sésamo"
        "sulfitos" -> "sulfitos"
        else -> codigo
    }
}