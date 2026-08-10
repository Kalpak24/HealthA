# HealthA 🧘‍♂️✨

HealthA is a modern, feature-rich Android wellness and fitness companion application. Built with Java and integrated with Google Firebase, it provides a dual-portal ecosystem (User and Admin) designed to track, schedule, and optimize daily physical activities, moods, and general health metrics.

---

## 🚀 Key Features

### 👤 Role-Based Portals (User & Admin)
- **User Portal:** Allows users to set up a comprehensive physical profile, track steps, participate in guided exercises/yoga, log their daily mood, and set wellness reminders.
- **Admin Portal:** Enables administrators to manage users, monitor app interactions, view metrics, and provide direct support/query responses.

### 🧠 Mood Tracking & Journaling
- **Express Your Mood:** An interactive mood-logging module where users select how they feel and write personal logs or daily inspirational quotes to keep themselves motivated.
- **Admin View:** Admins can view aggregated mood logs to understand general user trends.

### 🧘‍♀️ Guided Yoga & Exercises
- **Active Sessions:** Detailed, screen-guided yoga postures (e.g., Mountain Pose) with embedded descriptions, sequential step-by-step instructions, and persistent timer controls.
- **Progressive Flow:** Intuitive navigation (`Next`/`Previous`) through exercises to help users complete their workout routines smoothly.

### 📈 Health Profile & Analytics
- **Personalized Profile Setup:** Log physical details like Date of Birth, Gender, Height (cm), and Weight (kg).
- **Physical Insights:** Calculates physical parameters such as Age, BMI category (e.g., Healthy, Overweight), and health recommendations.

### 🔔 Persistent Reminder Service
- **Foreground Service:** Leverages a background system service (`MyForegroundService` with `RestartServiceReceiver`) to ensure reminders and notification alarms fire reliably, even if the device restarts.

---

## 🛠️ Tech Stack

- **Platform:** Android (Java)
- **Database:** Firebase Realtime Database (for synchronized real-time data storage)
- **Authentication:** Firebase Authentication (secure login/registration for users & admins)
- **Service Architecture:** Android Services & AlarmManager (foreground persistent notifications)
- **Build System:** Gradle (Kotlin DSL - `build.gradle.kts`)

---

## 🔒 Security & Secret Configuration

To prevent credential leakage on GitHub, the `google-services.json` file in this repository has been sanitized. 

### Setting Up Firebase API Keys:
To build and run the application with your own Firebase project:

1. Go to the [Firebase Console](https://console.firebase.google.com/) and create a new project.
2. Register an Android app under the packages listed in `google-services.json` (such as `com.example.healtha`).
3. Download your configuration file (`google-services.json`) from the project settings.
4. **Option A (Recommended):** Replace the file `app/google-services.json` entirely with the one you downloaded.
5. **Option B (Manual configuration):** If keeping the existing file structure, locate the `"current_key"` fields within `app/google-services.json` and insert your API Key:
   ```json
   "api_key": [
     {
       "current_key": "YOUR_FIREBASE_API_KEY"
     }
   ]
   ```
6. Build and compile the project using Android Studio.

---

## 📸 Screenshots Gallery

Here is a visual overview of the HealthA application:

| **Role Selection** | **Health Profile Setup** | **Guided Exercise (Yoga)** |
|:---:|:---:|:---:|
| !["Role Selection"](screenshots/role_selection.png) | !["Profile Setup"](screenshots/profile_setup.png) | !["Exercise Steps"](screenshots/exercise_steps.png) |

| **User Profile Dashboard** | **Admin Profile Dashboard** | **Admin Login** |
|:---:|:---:|:---:|
| !["User Profile"](screenshots/user_profile.png) | !["Admin Profile"](screenshots/admin_profile.png) | !["Admin Login"](screenshots/admin_login.png) |

| **Express Your Mood** | **Forgot Password Recovery** | **Contact Us / Support** |
|:---:|:---:|:---:|
| !["Express Mood"](screenshots/express_mood.png) | !["Forgot Password"](screenshots/forgot_password.png) | !["Contact Us"](screenshots/contact_us.png) |

| **Dashboard Navigation** |
|:---:|
| !["Dashboard Nav"](screenshots/dashboard_nav.png) |

---

## ⚙️ How to Build Locally

1. Clone this repository:
   ```bash
   git clone https://github.com/Kalpak24/HealthA.git
   ```
2. Open the project in **Android Studio**.
3. Place your valid `google-services.json` inside the `app/` folder as described in the [Security Configuration](#-security--secret-configuration) section.
4. Sync Gradle files and click **Run** to launch the app on an emulator or a physical device.
