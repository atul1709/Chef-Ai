Chef AI – Smart Recipe Finder & Ingredient Scanner

An Android application that uses Machine Learning (ML Kit) and the Spoonacular API to recommend recipes based on scanned or manually entered ingredients.

🧠 Overview

Chef AI is an intelligent Android mobile application that detects food ingredients using Google ML Kit Image Labeling and suggests relevant recipes using the Spoonacular API.
It also allows manual ingredient input for flexibility.
Recipes are displayed using a clean, responsive RecyclerView, with detailed views available for each recipe.

🚀 Features
🔍 Ingredient Detection

Capture food images using the camera

ML Kit identifies ingredients in real-time

Supports multiple ingredient scanning

📝 Manual Ingredient Entry

Text input field for manually typing ingredients

Useful when camera detection isn’t required

🍲 Recipe Suggestions

Fetches recipes from Spoonacular API

Displays images & titles using RecyclerView

Glide used for smooth image loading

📄 Recipe Details

Dedicated detail page

Large image + recipe title

⏳ Loading Indicators

ProgressBar for smooth user experience

Indicates API fetch or scanning process

🧪 Testing & Debugging

Tested across devices

Logcat used for error tracking

API accuracy and UI behavior validated

🛠 Tech Stack
Languages & SDK

Java

Android SDK

ML / AI

Google ML Kit (Image Labeling)

Networking

Retrofit

Spoonacular API

UI Components

RecyclerView

CardView

ImageView

ProgressBar

Libraries

Glide → Image loading

ML Kit → Ingredient identification

📐 Application Architecture
Workflow

Capture ingredient image

ML Kit labels image → ingredient names

User may also type ingredients manually

Retrofit sends ingredient list to Spoonacular API

Recipes returned → displayed in RecyclerView

User taps a recipe → opens detail screen

📂 Project Structure
.
├── MainActivity.java
├── Recipe.java
├── RecipeAdapter.java
├── RecipeDetailActivity.java
└── SplashActivity.java

📊 Results & Analysis

The app successfully:

Detects ingredients via ML Kit

Fetches dynamic recipes from Spoonacular

Provides clean UI navigation

Reduces food waste by suggesting recipes from available ingredients

Delivers fast & interactive experience

📘 References

Android Developers → android.com

Glide → github.com/bumptech/glide

Spoonacular API → api.spoonacular.com

ML Kit → developers.google.com/ml-kit/vision
