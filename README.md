# Project 75: Kavya-Kanaja (National Pride)
## Android App Development using GenAI

**MindMatrix VTU Internship Program**

**Kavya-Kanaja** (Poetry Granary) is a "Literary Revival" application designed to make Kannada poetry "Cool" again. It reconnects the younger generation with Karnataka's rich literary history through an elegant, book-like digital experience.

## The Vision
Karnataka has a 2,000-year-old literary history, but classical "Old Kannada" can be difficult for Gen-Z to understand. This app acts as a **"Duolingo for Kannada Literature,"** providing full-length masterpieces, accurate translations, and scholarly "Bhavartha" (essence) to help users appreciate the beauty of the language.

## App Features
- **50+ Masterpiece Poems**: A vast collection of 50+ classical and modern poems with full text, accurate translations, and detailed meanings.
- **Dynamic Bilingual UI**: Full support for both Kannada and English. The app dynamically converts poem titles, poet names, and content based on the user's language preference in settings.
- **Detailed Literary Descriptions**: Every poem now features a "good lengthy description" providing historical context, literary analysis, and philosophical depth.
- **Dedicated English Translation Section**: A special "Translation in English" feature in the poem detail view that remains in English regardless of the app's language mode, ensuring global accessibility.
- **Diverse Literary Heritage**: Includes Vachanas, Haridasa Kirtanas, Modern Navodaya poetry, and pioneering Christian Kannada literature.
- **Poet's Corner**: Biographies and famous works of legendary poets, featuring localized names and detailed histories.
- **Optimized Typography**: Carefully tuned font sizes and line heights (Serif) to ensure long-form poems are readable and aesthetically pleasing.
- **Poem of the Day**: A beautiful card featuring a famous verse that respects the user's language settings.
- **Listen & Learn**: High-quality audio support and Text-to-Speech (TTS) for understanding the rhythm of the verses in the original language.
- **Interactive Meanings**: Tapping difficult classical terms reveals their meanings instantly.

##  Technical Implementation

### **Architecture & Framework**
The application follows the modern **MVVM (Model-View-ViewModel)** architecture pattern.
- **UI Framework**: Built entirely with **Jetpack Compose** for a responsive, book-like layout.
- **Language Logic**: Implemented dynamic locale-aware content switching in `PoemDetailScreen`, `HomeScreen`, and Poet-related screens.
- **Theming**: A custom "Parchment" theme with optimized typography for clarity.

### **Data & Storage**
- **JSON Driven**: Content is managed via structured `poems.json` and `poets.json`.
- **Enhanced Metadata**: Expanded the `Poem` model to include `description` and `descriptionKn` fields, populating all 52 entries with rich, scholarly content.

## Impact Goals
- **Cultural Renaissance**: Reconnecting youth with their linguistic and literary roots.
- **Educational Enrichment**: Supporting students with full texts and scholarly interpretations in their preferred language.
- **Global Reach**: Providing consistent English descriptions to make Kannada literature accessible to a global audience.
- **Inclusivity**: Celebrating the contribution of all communities to the rich tapestry of Kannada literature.

---
*Developed as part of the MindMatrix VTU Internship Program.*


