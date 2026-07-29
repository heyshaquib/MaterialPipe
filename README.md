<h2 align="center"><b>MaterialPipe</b></h2>
<h4 align="center">A libre lightweight streaming front-end for Android, powered by Jetpack Compose and Material Design 3.</h4>

<hr>
<p align="center"><a href="#supported-services">Supported Services</a> &bull; <a href="#description">Description</a> &bull; <a href="#features">Features</a> &bull; <a href="#installation-and-updates">Installation and updates</a> &bull; <a href="#contribution">Contribution</a> &bull; <a href="#acknowledgements">Acknowledgements</a> &bull; <a href="#license">License</a></p>
<hr>

> [!warning]
> <b>THIS APP IS IN BETA, SO YOU MAY ENCOUNTER BUGS.</b>
> 
> <b>PUTTING MATERIALPIPE, OR ANY FORK OF IT, INTO THE GOOGLE PLAY STORE VIOLATES THEIR TERMS AND CONDITIONS.</b>

## Description

MaterialPipe is a modern, Material Design 3 redesign of the popular NewPipe application. Built entirely with Jetpack Compose, it offers a fresh, beautiful, and native Android experience while maintaining the core philosophy: providing a private, anonymous experience for using web-based media services.

MaterialPipe works by parsing the website or internal APIs of YouTube to fetch the required data. This means that you don't need a Google account to use MaterialPipe. 

Since it is free and open-source software, MaterialPipe does not use any proprietary libraries or frameworks, such as Google Play Services. This means you can use MaterialPipe on devices or custom ROMs that do not have Google apps installed.

**Powered by [NewPipe Extractor](https://github.com/TeamNewPipe/NewPipeExtractor).**

### Supported Services

MaterialPipe currently supports these services through the NewPipe Extractor:

* YouTube and YouTube Music

### Features

* **Modern UI:** Built entirely with Jetpack Compose and Material Design 3.
* **Privacy First:** No tracking, no account required.
* **High Quality:** Watch videos at resolutions up to 4K.
* **Background Audio:** Listen to audio in the background, only loading the audio stream to save data.
* **Popup Mode:** Floating player (Picture-in-Picture).
* **Live Streams:** Watch live streams.
* **Subtitles:** Show/hide subtitles/closed captions.
* **Search:** Search videos, channels, and playlists.
* **Playlists:** Create and manage local playlists, or search and watch remote playlists.
* **External Downloaders:** Route video links seamlessly to your favorite external downloading apps (e.g., Seal, YTDLnis).
* **SponsorBlock Integration:** Automatically skip sponsorships, intros, outros, and more.
* **Return YouTube Dislike:** See dislike counts natively within the app.
* **DeArrow Integration:** View community-sourced clickbait-free titles and thumbnails.
* **Subscriptions:** Subscribe to channels (without logging into any account) to keep track of your favorite creators.
* **History:** View and search your watch history.

## Installation and updates

You can install MaterialPipe by downloading the APK from the GitHub Releases page once available, or by building it from source.

### Build from source

To build a debug APK yourself:
1. Clone the repository.
2. Open the project in Android Studio.
3. Run `./gradlew assembleDebug` or build directly from the IDE.

## Contribution

Whether you have ideas, design changes, code cleaning, or even major code changes, help is always welcome. Since this project is built with Jetpack Compose, it is a great place to learn and experiment with modern Android UI development!

## Acknowledgements

This project wouldn't be possible without the incredible work of the following open-source projects and their communities:

* **[NewPipe](https://github.com/TeamNewPipe/NewPipe)**: For the core philosophy and the **[NewPipe Extractor](https://github.com/TeamNewPipe/NewPipeExtractor)**, which powers the video extraction and fetching logic.
* **[SponsorBlock](https://sponsor.ajay.app/)**: For providing the API and community-sourced data to skip in-video sponsor segments.
* **[Return YouTube Dislike](https://returnyoutubedislike.com/)**: For the API that restores dislike counts.
* **[DeArrow](https://dearrow.ajay.app/)**: For the API that provides community-sourced titles and thumbnails to replace clickbait.

## License
[![GNU GPLv3 Image](https://www.gnu.org/graphics/gplv3-127x51.png)](https://www.gnu.org/licenses/gpl-3.0.en.html)  

MaterialPipe is Free Software: You can use, study, share, and improve it at will. Specifically, you can redistribute and/or modify it under the terms of the [GNU General Public License](https://www.gnu.org/licenses/gpl.html) as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
