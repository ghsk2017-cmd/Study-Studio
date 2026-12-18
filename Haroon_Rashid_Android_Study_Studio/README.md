# Haroon Rashid Study Studio – Android App

Native Android Studio project for the Android companion app to Haroon Rashid Study Studio.

## Included
- Classes 6–10 chapter selector for Mathematics and Science (chapter lists carried over from the desktop project's curriculum map).
- Expandable, editable topic-note sections: explanation, worked examples/practice, daily-life applications, key points/formulae, misconceptions/self-assessment.
- Local persistence on the phone using Android SharedPreferences.
- AI Topic Explorer using the OpenAI Responses API, with optional web search.
- Separate Chapter Video Links tab: save and open a direct video/playlist URL for each selected class/subject/chapter.
- Editable lesson-plan field saved locally per chapter.

## Build and install
1. Install Android Studio (current stable) and Android SDK Platform 35.
2. Open this folder (`Haroon_Rashid_Android_Study_Studio`) in Android Studio.
3. Allow Gradle sync and install any prompted SDK components.
4. Connect an Android phone with USB debugging enabled, or start an emulator.
5. Press Run, or use **Build > Build APK(s)** to create an APK. The debug APK is normally at `app/build/outputs/apk/debug/app-debug.apk`.

## AI setup
The AI tab requires an OpenAI API key and internet access. Enter the key in the AI Topic Explorer; it is held in app memory for the current session only and is not written to app preferences. API usage is billed separately from ChatGPT subscriptions. Do not share your API key or distribute a build containing your key. For a school-wide deployment, use a secure backend proxy rather than embedding a shared key in the app.

## Important limitations
- This is an Android Studio source project, not a precompiled APK. Build it with Android Studio/Android SDK.
- Topic notes start with editable guidance text; they are not complete, verified NCERT notes for every chapter. The desktop Python note generator has not been ported in full.
- Video URLs are saved per chapter by the teacher/user. No video files are bundled, and the app does not invent or claim verified links.
- Lesson plans are editable local text records, not yet a complete auto-generated academic calendar or Word/PDF export system.
- Local notes, links and plans stay on this device; there is no cloud sync or student account system in this edition.
- Verify chapter titles against the NCERT edition prescribed by your school for the academic year.
