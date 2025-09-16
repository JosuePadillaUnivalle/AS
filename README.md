# 🫧 Juego de Burbujas - Proyecto de Concurrencia en Android

## 📋 Descripción del Proyecto

Este es un mini proyecto de Android Studio que demuestra el uso de **todos los conceptos de concurrencia** en Android:

- ✅ **Threads** - Para manejo de burbujas individuales
- ✅ **Handler** - Para comunicación entre threads y UI
- ✅ **Runnable** - Para tareas de movimiento y actualización
- ✅ **Executors** - Para gestión de pools de threads
- ✅ **Callables** - Para cálculos complejos de puntuación
- ✅ **Futures** - Para manejo de resultados asíncronos

## 🎮 Cómo Jugar

1. **Inicia el juego** tocando el botón "🎮 JUGAR 🎮" en la pantalla de inicio
2. **Toca las burbujas** que aparecen en pantalla:
   - 🟢 **Verdes**: +10 puntos (burbujas buenas, velocidad normal)
   - 🔴 **Rojas**: -5 puntos (burbujas trampa que BLOQUEAN las verdes)
   - 🟡 **Amarillas**: +25 puntos (burbujas especiales súper rápidas y pequeñas)
3. **¡Cuidado con las burbujas rojas!** Si tocas una zona donde hay una roja, te quita puntos aunque también haya una verde
4. **Las burbujas amarillas** son pequeñas y súper rápidas - ¡atrápalas si puedes!
5. **Intenta conseguir la mayor puntuación** en 30 segundos

## 🏗️ Arquitectura del Proyecto

### Clases Principales

#### 1. **Bubble.java**
- Representa cada burbuja del juego
- Diferentes tipos: GOOD, TRAP, SPECIAL
- Maneja su propio movimiento y dibujo
- **Demuestra**: Encapsulación y polimorfismo

#### 2. **BubbleGameView.java**
- Vista personalizada que extiende View
- Maneja el dibujo de todas las burbujas
- Detecta toques del usuario
- **Demuestra**: Canvas, detección de eventos, CopyOnWriteArrayList

#### 3. **BubbleGameManager.java**
- Gestor principal del juego
- Coordina todos los threads y executors
- **Demuestra**: 
  - `ExecutorService` para pools de threads
  - `ScheduledExecutorService` para tareas programadas
  - `Handler` para comunicación con UI thread
  - `Callable` y `Future` para cálculos asíncronos
  - `Runnable` para tareas continuas

#### 4. **MainActivity.java**
- Activity principal que integra todo
- Implementa la interfaz GameEventListener
- **Demuestra**: 
  - Comunicación entre threads y UI
  - Manejo del ciclo de vida de la Activity

## 🔧 Conceptos de Concurrencia Implementados

### 1. **Threads**
```java
// Cada burbuja se mueve en su propio contexto
bubbleExecutor = Executors.newFixedThreadPool(10);
```

### 2. **Handler**
```java
// Comunicación thread-safe con UI
private Handler uiHandler = new Handler(Looper.getMainLooper());
uiHandler.post(() -> {
    // Actualizar UI desde cualquier thread
});
```

### 3. **Runnable**
```java
// Tareas continuas de actualización
Runnable gameUpdateRunnable = new Runnable() {
    @Override
    public void run() {
        // Lógica de actualización del juego
    }
};
```

### 4. **ExecutorService**
```java
// Pool de threads para manejar burbujas
ExecutorService bubbleExecutor = Executors.newFixedThreadPool(10);
ScheduledExecutorService gameExecutor = Executors.newScheduledThreadPool(2);
```

### 5. **Callable y Future**
```java
// Cálculos complejos asíncronos
Callable<TouchResult> touchCallable = new Callable<TouchResult>() {
    @Override
    public TouchResult call() throws Exception {
        // Cálculo complejo de puntuación
        return result;
    }
};

Future<TouchResult> future = bubbleExecutor.submit(touchCallable);
TouchResult result = future.get(); // Esperar resultado
```

## 🎯 Características del Juego

### Tipos de Burbujas
- **Burbujas Buenas (Verdes)**: +10 puntos, velocidad normal, tamaño medio
- **Burbujas Trampa (Rojas)**: -5 puntos, velocidad media, tamaño grande (BLOQUEAN)
- **Burbujas Especiales (Amarillas)**: +25 puntos, velocidad súper rápida, tamaño pequeño

### Mecánicas de Juego
- **Pantalla de inicio profesional** con fondo animado de burbujas flotantes
- **Gradientes y efectos visuales** de alta calidad
- **Iconos personalizados** para cada tipo de burbuja
- **Generación automática** de burbujas cada 600ms (más rápido)
- **Sistema de obstáculos**: Las burbujas rojas bloquean las verdes
- **Temporizador** de 30 segundos
- **Sistema de puntuación** en tiempo real con colores dinámicos
- **Pausa/Reanudar** del juego
- **Reiniciar** juego en cualquier momento
- **Estadísticas finales** al terminar con regreso automático al inicio

### Efectos Visuales Profesionales
- **Fondo animado** con burbujas flotantes en movimiento continuo
- **Gradientes profesionales** de azul profundo a azul cielo
- **Efectos de sombra y profundidad** en todos los elementos
- **Iconos personalizados** con gradientes y brillos
- **Botones con efectos** de presión y elevación
- **Tipografía mejorada** con sombras y espaciado
- **Panel de información** semi-transparente con bordes redondeados
- **Animaciones suaves** en burbujas del juego
- **Colores dinámicos** en la UI según el estado del juego

## 🚀 Cómo Ejecutar

1. Abre el proyecto en Android Studio
2. Conecta un dispositivo Android o inicia un emulador
3. Ejecuta la aplicación
4. ¡Disfruta del juego!

## 📚 Conceptos de Concurrencia Demostrados

Este proyecto es perfecto para entender:

- **Thread Safety**: Uso de CopyOnWriteArrayList y sincronización
- **UI Thread**: Comunicación segura entre threads y UI
- **Thread Pools**: Gestión eficiente de múltiples threads
- **Asynchronous Programming**: Callable/Future para operaciones complejas
- **Scheduled Tasks**: Tareas programadas con ScheduledExecutorService
- **Resource Management**: Limpieza adecuada de recursos

## 🎓 Valor Educativo

Este proyecto demuestra de manera práctica y divertida todos los conceptos de concurrencia en Android, haciendo que sea fácil de entender y explicar. Es ideal para:

- Estudiantes de programación Android
- Desarrolladores que quieren entender concurrencia
- Presentaciones técnicas sobre threading en Android
- Proyectos de demostración de conceptos avanzados

¡Disfruta programando y jugando! 🎮✨
