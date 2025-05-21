# 🎬 MovieApp

**MovieApp** is a modern Android application built with **Jetpack Compose**, **Room**, and **Koin** utilizing  **TMDB API**. It allows users to search, rate, and manage a personal movie collection, along with editing their profile.

---

## 📱 Features

- api TMDB 
- 🔍 Browse and search movies with pagination support
- 📄 View detailed movie information including genres and cast
- ⭐ Rate and manage your own watched movie list
- 👤 Edit user profile
- 🗂 Offline support via Room database
- ⚙️ Dependency injection with Koin

---

## 🛠️ Tech Stack

- **Kotlin**
- **Jetpack Compose** (UI)
- **Room** (Local database)
- **Koin** (DI)
- **Retrofit** (Network requests)
- **Paging 3** (Efficient loading)
- **DataStore** (User preferences)

---

## 📁 Project Structure

movieapp/
- MainActivity #Entrypoint
- MovieApp # Koin setup
- data/
   - db/ # Room entities, DAOs, databases 
   - local/ # Local models & preferences
   - paging/ # PagingSources
   - remote/ # API services & DTOs
   - repository/
- di/ koin modules
- models/
- notification/ #Woker, Receiver
- ui/
   - components/
   - navigation/ #Routing
   - screens/ 
   - theme/
   - viewmodels/
- utils/ #Constants, helpers 

---

## 🚀 Getting Started

### ✅ Prerequisites

- Android Studio Giraffe or newer
- Kotlin 1.9+
- Android SDK 33+

### ▶️ Running the App

1. Clone the project:
   ```bash
   git clone https://gitlab.com/your-username/movieapp.git
   cd movieapp
2. Open with Android Studio

3. Let Gradle sync, then run the app on an emulator or physical device

---

### Note
- dark mode support (light mode not properly set up)

---

### 👤 User Profile
Users can:

- Set their name and surname

- Choose an avatar image - DataStore (saving not working properly yet via version 1.0.0)

- Rate movies they've watched

---

### 📦 Future Enhancements
- Add light mode support

- Improve test coverage with unit and UI tests

- Add multi-user support

- Allow sharing movie ratings with friends
