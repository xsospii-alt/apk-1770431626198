To create a complete Android Kotlin calculator app, I'll provide the essential files. You can create a new Android Studio project with an "Empty Activity" template and then replace the contents of these files.

---

**Project Setup Steps (in Android Studio):**

1.  **Start a New Android Studio Project:**
    *   Open Android Studio.
    *   Click "New Project".
    *   Select "Empty Activity" and click "Next".
    *   Configure your project:
        *   **Name:** `CalculatorApp` (or whatever you prefer)
        *   **Package name:** `com.example.calculatorapp` (or your desired package)
        *   **Save location:** Choose a directory.
        *   **Language:** `Kotlin`
        *   **Minimum SDK:** `API 24: Android 7.0 (Nougat)` (or higher, this is a common choice)
    *   Click "Finish".

2.  **Replace File Contents:**
    *   Once the project loads, navigate to the files listed below in the Project explorer (usually `app > src > main > ...`).
    *   Open each file and replace its entire content with the code provided.

---

**1. `app/src/main/java/com/example/calculatorapp/MainActivity.kt`**

```kotlin
package com.example.calculatorapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.calculatorapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var currentNumber: String = ""
    private var currentOperator: String? = null
    private var firstOperand: Double = 0.0
    private var isNewOperation: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set up number button click listeners
        binding.btn0.setOnClickListener { onDigitClick(it) }
        binding.btn1.setOnClickListener { onDigitClick(it) }
        binding.btn2.setOnClickListener { onDigitClick(it) }
        binding.btn3.setOnClickListener { onDigitClick(it) }
        binding.btn4.setOnClickListener { onDigitClick(it) }
        binding.btn5.setOnClickListener { onDigitClick(it) }
        binding.btn6.setOnClickListener { onDigitClick(it) }
        binding.btn7.setOnClickListener { onDigitClick(it) }
        binding.btn8.setOnClickListener { onDigitClick(it) }
        binding.btn9.setOnClickListener { onDigitClick(it) }
        binding.btnDecimal.setOnClickListener { onDecimalClick() }

        // Set up operator button click listeners
        binding.btnAdd.setOnClickListener { onOperatorClick(it) }
        binding.btnSubtract.setOnClickListener { onOperatorClick(it) }
        binding.btnMultiply.setOnClickListener { onOperatorClick(it) }
        binding.btnDivide.setOnClickListener { onOperatorClick(it) }

        // Set up other buttons
        binding.btnClear.setOnClickListener { onClearClick() }
        binding.btnEquals.setOnClickListener { onEqualsClick() }
        binding.btnBackspace.setOnClickListener { onBackspaceClick() }
        binding.btnPlusMinus.setOnClickListener { onPlusMinusClick() }
    }

    private fun onDigitClick(view: View) {
        val button = view as Button
        if (isNewOperation) {
            currentNumber = button.text.toString()
            isNewOperation = false
        } else {
            if (currentNumber == "0" && button.text.toString() == "0") {
                // Do nothing if trying to add '0' to '0'
            } else if (currentNumber == "0" && button.text.toString() != "0") {
                currentNumber = button.text.toString() // Replace '0' with the new digit
            } else {
                currentNumber += button.text.toString()
            }
        }
        updateDisplay()
    }

    private fun onDecimalClick() {
        if (isNewOperation) {
            currentNumber = "0."
            isNewOperation = false
        } else if (!currentNumber.contains(".")) {
            currentNumber += "."
        }
        updateDisplay()
    }

    private fun onOperatorClick(view: View) {
        val button = view as Button
        if (currentNumber.isNotEmpty() && !isNewOperation) {
            if (currentOperator != null) {
                // If an operator was already pressed, calculate the previous operation first
                calculateResult()
            }
            firstOperand = currentNumber.toDouble()
            currentOperator = button.text.toString()
            isNewOperation = true
        } else if (currentNumber.isEmpty() && currentOperator == null) {
            // If nothing entered, assume 0 as first operand
            firstOperand = 0.0
            currentOperator = button.text.toString()
            isNewOperation = true
        } else if (currentNumber.isNotEmpty() && isNewOperation) {
            // If a number is displayed and a new operator is pressed, just change the operator
            currentOperator = button.text.toString()
        }
        // Update display to show current first operand and operator (optional, but good for UX)
        binding.tvResult.text = formatNumber(firstOperand) + " " + currentOperator
    }

    private fun onEqualsClick() {
        if (currentOperator != null && currentNumber.isNotEmpty()) {
            calculateResult()
            currentOperator = null
            isNewOperation = true
        }
    }

    private fun calculateResult() {
        val secondOperand = currentNumber.toDoubleOrNull() ?: return // Don't calculate if no second operand
        var result = 0.0

        when (currentOperator) {
            "+" -> result = firstOperand + secondOperand
            "-" -> result = firstOperand - secondOperand
            "*" -> result = firstOperand * secondOperand
            "/" -> {
                if (secondOperand != 0.0) {
                    result = firstOperand / secondOperand
                } else {
                    binding.tvResult.text = "Error"
                    resetCalculatorState()
                    return
                }
            }
        }
        currentNumber = result.toString()
        firstOperand = result
        updateDisplay()
    }

    private fun onClearClick() {
        resetCalculatorState()
        updateDisplay()
    }

    private fun onBackspaceClick() {
        if (currentNumber.isNotEmpty() && !isNewOperation) {
            currentNumber = currentNumber.dropLast(1)
            if (currentNumber.isEmpty() || currentNumber == "-") {
                currentNumber = "0"
                isNewOperation = true // If cleared to empty, treat as new operation start
            }
            updateDisplay()
        } else if (isNewOperation && currentOperator != null) {
            // If an operator was just pressed and no new number, clear the operator
            currentOperator = null
            updateDisplay() // Update to show previous result without operator
        }
    }

    private fun onPlusMinusClick() {
        if (currentNumber.isNotEmpty() && currentNumber != "0") {
            if (currentNumber.startsWith("-")) {
                currentNumber = currentNumber.substring(1)
            } else {
                currentNumber = "-$currentNumber"
            }
            updateDisplay()
        } else if (currentNumber.isEmpty() && firstOperand != 0.0 && isNewOperation) {
            // If no current number but a previous result, negate the previous result
            firstOperand = -firstOperand
            currentNumber = firstOperand.toString()
            updateDisplay()
        }
    }

    private fun updateDisplay() {
        if (currentNumber.isEmpty() && currentOperator == null && firstOperand == 0.0 && isNewOperation) {
            binding.tvResult.text = "0"
        } else if (isNewOperation && currentOperator != null) {
            // When an operator is pressed, show the first operand and the operator
            binding.tvResult.text = "${formatNumber(firstOperand)} $currentOperator"
        } else {
            binding.tvResult.text = formatNumber(currentNumber.toDoubleOrNull() ?: 0.0)
        }
    }

    private fun resetCalculatorState() {
        currentNumber = ""
        currentOperator = null
        firstOperand = 0.0
        isNewOperation = true
    }

    // Helper to format numbers, removing trailing .0 if it's an integer
    private fun formatNumber(number: Double): String {
        return if (number == number.toLong().toDouble()) {
            number.toLong().toString()
        } else {
            number.toString()
        }
    }
}
```

---

**2. `app/src/main/res/layout/activity_main.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#212121"
    tools:context=".MainActivity">

    <TextView
        android:id="@+id/tvResult"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="16dp"
        android:layout_marginEnd="16dp"
        android:layout_marginBottom="8dp"
        android:gravity="end"
        android:text="0"
        android:textColor="@android:color/white"
        android:textSize="60sp"
        app:layout_constraintBottom_toTopOf="@+id/guideline_top_buttons"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent" />

    <androidx.constraintlayout.widget.Guideline
        android:id="@+id/guideline_top_buttons"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        app:layout_constraintGuide_percent="0.35" />

    <!-- Row 1: AC, +/-, %, / -->
    <Button
        android:id="@+id/btnClear"
        style="@style/CalculatorButton.Function"
        android:text="AC"
        app:layout_constraintBottom_toTopOf="@+id/btn7"
        app:layout_constraintEnd_toStartOf="@+id/btnPlusMinus"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="@+id/guideline_top_buttons" />

    <Button
        android:id="@+id/btnPlusMinus"
        style="@style/CalculatorButton.Function"
        android:text="+/-"
        app:layout_constraintBottom_toTopOf="@+id/btn8"
        app:layout_constraintEnd_toStartOf="@+id/btnBackspace"
        app:layout_constraintStart_toEndOf="@+id/btnClear"
        app:layout_constraintTop_toTopOf="@+id/guideline_top_buttons" />

    <ImageButton
        android:id="@+id/btnBackspace"
        style="@style/CalculatorButton.Function"
        android:contentDescription="@string/backspace"
        android:padding="20dp"
        android:scaleType="fitCenter"
        android:src="@drawable/ic_backspace"
        app:layout_constraintBottom_toTopOf="@+id/btn9"
        app:layout_constraintEnd_toStartOf="@+id/btnDivide"
        app:layout_constraintStart_toEndOf="@+id/btnPlusMinus"
        app:layout_constraintTop_toTopOf="@+id/guideline_top_buttons" />

    <Button
        android:id="@+id/btnDivide"
        style="@style/CalculatorButton.Operator"
        android:text="/"
        app:layout_constraintBottom_toTopOf="@+id/btnMultiply"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toEndOf="@+id/btnBackspace"
        app:layout_constraintTop_toTopOf="@+id/guideline_top_buttons" />

    <!-- Row 2: 7, 8, 9, * -->
    <Button
        android:id="@+id/btn7"
        style="@style/CalculatorButton.Number"
        android:text="7"
        app:layout_constraintBottom_toTopOf="@+id/btn4"
        app:layout_constraintEnd_toStartOf="@+id/btn8"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@+id/btnClear" />

    <Button
        android:id="@+id/btn8"
        style="@style/CalculatorButton.Number"
        android:text="8"
        app:layout_constraintBottom_toTopOf="@+id/btn5"
        app:layout_constraintEnd_toStartOf="@+id/btn9"
        app:layout_constraintStart_toEndOf="@+id/btn7"
        app:layout_constraintTop_toBottomOf="@+id/btnPlusMinus" />

    <Button
        android:id="@+id/btn9"
        style="@style/CalculatorButton.Number"
        android:text="9"
        app:layout_constraintBottom_toTopOf="@+id/btn6"
        app:layout_constraintEnd_toStartOf="@+id/btnMultiply"
        app:layout_constraintStart_toEndOf="@+id/btn8"
        app:layout_constraintTop_toBottomOf="@+id/btnBackspace" />

    <Button
        android:id="@+id/btnMultiply"
        style="@style/CalculatorButton.Operator"
        android:text="*"
        app:layout_constraintBottom_toTopOf="@+id/btnSubtract"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toEndOf="@+id/btn9"
        app:layout_constraintTop_toBottomOf="@+id/btnDivide" />

    <!-- Row 3: 4, 5, 6, - -->
    <Button
        android:id="@+id/btn4"
        style="@style/CalculatorButton.Number"
        android:text="4"
        app:layout_constraintBottom_toTopOf="@+id/btn1"
        app:layout_constraintEnd_toStartOf="@+id/btn5"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@+id/btn7" />

    <Button
        android:id="@+id/btn5"
        style="@style/CalculatorButton.Number"
        android:text="5"
        app:layout_constraintBottom_toTopOf="@+id/btn2"
        app:layout_constraintEnd_toStartOf="@+id/btn6"
        app:layout_constraintStart_toEndOf="@+id/btn4"
        app:layout_constraintTop_toBottomOf="@+id/btn8" />

    <Button
        android:id="@+id/btn6"
        style="@style/CalculatorButton.Number"
        android:text="6"
        app:layout_constraintBottom_toTopOf="@+id/btn3"
        app:layout_constraintEnd_toStartOf="@+id/btnSubtract"
        app:layout_constraintStart_toEndOf="@+id/btn5"
        app:layout_constraintTop_toBottomOf="@+id/btn9" />

    <Button
        android:id="@+id/btnSubtract"
        style="@style/CalculatorButton.Operator"
        android:text="-"
        app:layout_constraintBottom_toTopOf="@+id/btnAdd"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toEndOf="@+id/btn6"
        app:layout_constraintTop_toBottomOf="@+id/btnMultiply" />

    <!-- Row 4: 1, 2, 3, + -->
    <Button
        android:id="@+id/btn1"
        style="@style/CalculatorButton.Number"
        android:text="1"
        app:layout_constraintBottom_toTopOf="@+id/btn0"
        app:layout_constraintEnd_toStartOf="@+id/btn2"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@+id/btn4" />

    <Button
        android:id="@+id/btn2"
        style="@style/CalculatorButton.Number"
        android:text="2"
        app:layout_constraintBottom_toTopOf="@+id/btn0"
        app:layout_constraintEnd_toStartOf="@+id/btn3"
        app:layout_constraintStart_toEndOf="@+id/btn1"
        app:layout_constraintTop_toBottomOf="@+id/btn5" />

    <Button
        android:id="@+id/btn3"
        style="@style/CalculatorButton.Number"
        android:text="3"
        app:layout_constraintBottom_toTopOf="@+id/btnDecimal"
        app:layout_constraintEnd_toStartOf="@+id/btnAdd"
        app:layout_constraintStart_toEndOf="@+id/btn2"
        app:layout_constraintTop_toBottomOf="@+id/btn6" />

    <Button
        android:id="@+id/btnAdd"
        style="@style/CalculatorButton.Operator"
        android:text="+"
        app:layout_constraintBottom_toTopOf="@+id/btnEquals"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toEndOf="@+id/btn3"
        app:layout_constraintTop_toBottomOf="@+id/btnSubtract" />

    <!-- Row 5: 0, ., = -->
    <Button
        android:id="@+id/btn0"
        style="@style/CalculatorButton.Number"
        android:text="0"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toStartOf="@+id/btnDecimal"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@+id/btn1" />

    <Button
        android:id="@+id/btnDecimal"
        style="@style/CalculatorButton.Number"
        android:text="."
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toStartOf="@+id/btnEquals"
        app:layout_constraintStart_toEndOf="@+id/btn0"
        app:layout_constraintTop_toBottomOf="@+id/btn3" />

    <Button
        android:id="@+id/btnEquals"
        style="@style/CalculatorButton.Operator"
        android:text="="
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toEndOf="@+id/btnDecimal"
        app:layout_constraintTop_toBottomOf="@+id/btnAdd" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

**3. `app/src/main/res/values/styles.xml` (Create this file if it doesn't exist, or add to `themes.xml`)**

*   If you're using a newer Android Studio project, `styles.xml` might not exist. You can add these styles directly into `themes.xml` (e.g., `themes.xml` or `themes.xml (Night)`). If you add to `themes.xml`, make sure it's inside the `<resources>` tag.
*   **For modern Android Studio projects (API 31+ usually):** Add these styles to `app/src/main/res/values/themes.xml` inside the `<resources>` block.

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Base application theme. -->
    <style name="Theme.CalculatorApp" parent="Theme.MaterialComponents.DayNight.NoActionBar">
        <!-- Primary brand color. -->
        <item name="colorPrimary">@color/purple_200</item>
        <item name="colorPrimaryVariant">@color/purple_700</item>
        <item name="colorOnPrimary">@color/white</item>
        <!-- Secondary brand color. -->
        <item name="colorSecondary">@color/teal_200</item>
        <item name="colorSecondaryVariant">@color/teal_700</item>
        <item name="colorOnSecondary">@color/black</item>
        <!-- Status bar color. -->
        <item name="android:statusBarColor">?attr/colorPrimaryVariant</item>
        <!-- Customize your theme here. -->
    </style>

    <!-- Calculator Button Base Style -->
    <style name="CalculatorButton" parent="Widget.MaterialComponents.Button">
        <item name="android:layout_width">0dp</item>
        <item name="android:layout_height">0dp</item>
        <item name="android:layout_weight">1</item>
        <item name="android:textSize">32sp</item>
        <item name="android:textColor">@android:color/white</item>
        <item name="android:gravity">center</item>
        <item name="android:layout_margin">4dp</item>
        <item name="cornerRadius">32dp</item>
        <item name="android:insetTop">0dp</item>
        <item name="android:insetBottom">0dp</item>
    </style>

    <!-- Number Button Style -->
    <style name="CalculatorButton.Number" parent="CalculatorButton">
        <item name="backgroundTint">#424242</item>
    </style>

    <!-- Operator Button Style -->
    <style name="CalculatorButton.Operator" parent="CalculatorButton">
        <item name="backgroundTint">#FF9800</item>
    </style>

    <!-- Function Button Style (AC, +/-, Backspace) -->
    <style name="CalculatorButton.Function" parent="CalculatorButton">
        <item name="backgroundTint">#616161</item>
    </style>

</resources>
```

---

**4. `app/src/main/res/values/colors.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="purple_200">#FFBB86FC</color>
    <color name="purple_500">#FF6200EE</color>
    <color name="purple_700">#FF3700B3</color>
    <color name="teal_200">#FF03DAC5</color>
    <color name="teal_700">#FF018786</color>
    <color name="black">#FF000000</color>
    <color name="white">#FFFFFFFF</color>
</resources>
```

---

**5. `app/src/main/res/values/strings.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">CalculatorApp</string>
    <string name="backspace">Backspace</string>
</resources>
```

---

**6. `app/src/main/res/drawable/ic_backspace.xml` (Create this file)**

*   Right-click on `res/drawable` -> New -> Vector Asset.
*   Click on "Clip Art" icon.
*   Search for "backspace" and select the icon.
*   Name it `ic_backspace`.
*   Click "Next" then "Finish".

---

**7. `app/build.gradle.kts (Module :app)`**

*   Ensure you have `viewBinding` enabled. It should be by default in new projects.

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.calculatorapp"
    compileSdk = 34 // Or latest stable SDK

    defaultConfig {
        applicationId = "com.example.calculatorapp"
        minSdk = 24
        targetSdk = 34 // Or latest stable SDK
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        viewBinding = true // Enable View Binding
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
```

---

**8. `build.gradle.kts (Project :CalculatorApp)`**

```kotlin
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    id("com.android.application") version "8.2.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.0" apply false
}
```
*(Note: Versions might differ slightly based on your Android Studio setup, but these should be compatible.)*

---

**To Run the App:**

1.  **Sync Project with Gradle Files:** Click the "Sync Project with Gradle Files" button (elephant icon) in Android Studio.
2.  **Run on Emulator/Device:** Select an AVD (Android Virtual Device) or connect a physical device, then click the "Run" button (green triangle).

You should now have a functional calculator app!