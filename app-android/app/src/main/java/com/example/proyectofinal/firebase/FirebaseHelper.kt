package com.example.proyectofinal.firebase

// FirebaseHelper: paquete conservado para compatibilidad.
// El acceso a Firebase Authentication se hace directamente desde
// com.google.firebase.auth.FirebaseAuth en los ViewModels.
//
// Historicamente este archivo exponia Firebase Realtime Database,
// pero desde la migracion a MySQL la persistencia de datos de usuario
// se realiza mediante el microservicio Node.js + MySQL desplegado
// en el cluster Kubernetes institucional.
object FirebaseHelper
