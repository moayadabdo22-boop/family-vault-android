# Family Vault - Android Application

A secure Android application designed to help family members store and access important household information like Wi-Fi passwords, device PINs, appliance codes, and notes.

## Features

### Authentication & User Management
- **Registration Flow**: Users can register with full name, email, password, and role selection
- **Summary Confirmation**: Review and confirm registration details before saving
- **Login System**: Secure login with email and password
- **Auto-login**: Automatically logs in if user is already authenticated

### Home Interface
- **ViewPager2 with TabLayout**: Swipe between Passwords and Notes tabs
- **Floating Action Button**: Quick access to add new items
- **Logout Functionality**: Secure logout from the home screen

### Password Management
- **Add Passwords**: Store passwords with title, value, and category
- **Categories**: Pre-defined categories (Wi-Fi, Device PIN, Appliance Code, Website, Other)
- **Mask/Unmask**: Tap to reveal/hide password values for security
- **Delete Passwords**: Remove unwanted password entries
- **RecyclerView**: Smooth scrolling list of all passwords

### Notes Management
- **Add Notes**: Create notes with title and content
- **Edit Notes**: Modify existing notes
- **Delete Notes**: Remove unwanted notes
- **RecyclerView**: Smooth scrolling list of all notes

### Data Persistence
- **SharedPreferences**: Local storage for user data, passwords, and notes
- **JSON Serialization**: Uses Gson for object serialization
- **Offline Ready**: Works completely offline without internet connection

## Technical Specifications

- **Language**: Java (100% - No Kotlin)
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Architecture**: Single Activity with Fragments
- **UI Components**: Material Design Components
- **Navigation**: Fragment-based with ViewPager2
- **Data Storage**: SharedPreferences with JSON

## Libraries Used

- **AndroidX**: AppCompat, Fragment, RecyclerView, ViewPager2
- **Material Components**: TextInputLayout, Button, CardView, TabLayout
- **Gson**: JSON serialization/deserialization

## Project Structure

```
FamilyVault/
├── app/
│   ├── src/main/
│   │   ├── java/com/familyvault/
│   │   │   ├── model/
│   │   │   │   ├── User.java
│   │   │   │   ├── PasswordItem.java
│   │   │   │   └── NoteItem.java
│   │   │   ├── ui/
│   │   │   │   ├── LoginActivity.java
│   │   │   │   ├── RegisterActivity.java
│   │   │   │   ├── SummaryActivity.java
│   │   │   │   ├── HomeActivity.java
│   │   │   │   └── fragments/
│   │   │   │       ├── PasswordsFragment.java
│   │   │   │       └── NotesFragment.java
│   │   │   ├── adapters/
│   │   │   │   ├── PasswordAdapter.java
│   │   │   │   └── NoteAdapter.java
│   │   │   └── utils/
│   │   │       └── Prefs.java
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   ├── values/
│   │   │   ├── drawable/
│   │   │   └── menu/
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
├── settings.gradle
└── README.md
```

## Setup Instructions

### Prerequisites

1. **Android Studio** (Recommended version: 2022.3.1 or higher)
2. **Java Development Kit (JDK)** - Version 8 or higher
3. **Android SDK** with API level 24+ installed

### Step-by-Step Setup

1. **Extract the Project**
   ```bash
   # If you have the project in a ZIP file, extract it
   unzip FamilyVault.zip
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Click "Open an Existing Project"
   - Navigate to the `FamilyVault` folder
   - Click "OK"
   - Wait for Android Studio to sync and build the project

3. **Configure SDK Path** (If needed)
   - If Android Studio prompts for SDK path, set it to your Android SDK location
   - Or edit `local.properties` file and set:
     ```
     sdk.dir=/path/to/your/android/sdk
     ```

4. **Build the Project**
   - Click "Build" → "Make Project" (or press Ctrl+F9)
   - Wait for the build to complete successfully

5. **Run the App**
   - Connect an Android device or start an emulator
   - Click "Run" → "Run 'app'" (or press Shift+F10)
   - Select your device/emulator
   - The app will install and launch automatically

## App Flow

1. **First Launch**: Registration screen appears
2. **Register**: Fill in details → Summary screen → Confirm
3. **Login**: Use registered email and password
4. **Home**: Swipe between Passwords and Notes tabs
5. **Add Items**: Use the + button to add passwords or notes
6. **Logout**: Use the menu option to logout

## Adding Checkboxes, Radio Buttons, and Gender Selection

As you mentioned you want to add these features later, here's how you can modify the registration screen:

### Step 1: Update the layout (`activity_register.xml`)

Add these elements inside the main LinearLayout:

```xml
<!-- Gender Selection with RadioButtons -->
<TextView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="Gender"
    android:textSize="16sp"
    android:layout_marginTop="16dp" />

<RadioGroup
    android:id="@+id/radioGroupGender"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:layout_marginTop="8dp">
    
    <RadioButton
        android:id="@+id/radioMale"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Male" />
        
    <RadioButton
        android:id="@+id/radioFemale"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Female"
        android:layout_marginStart="16dp" />
</RadioGroup>

<!-- Checkbox for Terms and Conditions -->
<CheckBox
    android:id="@+id/checkboxTerms"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="I agree to the terms and conditions"
    android:layout_marginTop="16dp" />

<!-- Additional Checkboxes -->
<CheckBox
    android:id="@+id/checkboxNewsletter"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="Subscribe to newsletter"
    android:layout_marginTop="8dp" />
```

### Step 2: Update RegisterActivity.java

Add these fields:
```java
private RadioGroup radioGroupGender;
private CheckBox checkboxTerms;
private CheckBox checkboxNewsletter;
```

In `register()` method, add validation:
```java
// Get selected gender
int selectedGender = radioGroupGender.getCheckedRadioButtonId();
if (selectedGender == -1) {
    Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
    return;
}
RadioButton radioButton = findViewById(selectedGender);
String gender = radioButton.getText().toString();

// Check terms and conditions
if (!checkboxTerms.isChecked()) {
    Toast.makeText(this, "Please accept terms and conditions", Toast.LENGTH_SHORT).show();
    return;
}

boolean newsletter = checkboxNewsletter.isChecked();
```

### Step 3: Update User model

Add gender and newsletter fields to the User class:
```java
private String gender;
private boolean newsletter;

// Add getters and setters
```

## Troubleshooting

### Common Issues

1. **SDK Not Found**
   - Solution: Update `local.properties` with correct Android SDK path

2. **Build Fails**
   - Solution: Click "File" → "Sync Project with Gradle Files"

3. **App Crashes on Launch**
   - Solution: Check Logcat for error messages, ensure all permissions are granted

4. **View Binding Errors**
   - Solution: Clean and rebuild the project (Build → Clean Project)

### Development Tips

- Use `Log.d(TAG, "message")` for debugging
- Check SharedPreferences data in Device File Explorer
- Use Layout Inspector for UI debugging
- Test on multiple Android versions for compatibility

## Security Considerations

⚠️ **Important**: This is a course project. For production use:

1. **Encrypt Sensitive Data**: Use EncryptedSharedPreferences or SQLCipher
2. **Input Validation**: Add more robust validation and sanitization
3. **Secure Storage**: Consider using Android's Keystore system
4. **Obfuscation**: Use ProGuard or R8 for code obfuscation
5. **Certificate Pinning**: Implement for network communications (if added)

## License

This project is created for educational purposes as part of an Android Development course.

## Author
**Moayad Abduljawad Rabah**: Student ID: 20224378

**Mohannad Ahmad Sa'adat Abuayyash**: Student ID: 20222671

Course: Android Development

---

**Happy Coding!** 🚀