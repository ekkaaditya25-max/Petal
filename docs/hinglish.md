# Petal kaise use karein

**[Petal 2.2 APK](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.2.0/Petal-2.2.apk)** · [Share karne ke liye ZIP](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.2.0/Petal-2.2-Share.zip) · [Illustrated PDF](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.2.0/Petal-2.2-Blueprint.pdf) · [First-lock guide](first-lock-hinglish.pdf) · [App ka blueprint](blueprint.md)

Petal Android 9 ya uske baad ke versions ke liye free hai. Iske liye account, subscription ya KLCK app install karna zaroori nahi hai.

## Download aur setup

1. Upar APK link kholein. Share ZIP mein `Petal-2.2.apk` seedha milega. Source ZIP mein ye `downloads` folder mein hai.
2. [Signature aur checksum](../SECURITY.md) verify karke Android installer ke steps follow karein. Purane signed Petal 2.0 ya 2.1 ke upar update kar sakte hain.
3. **Rose Paper V2** pehle se included hai. Apni theme ke liye **Select .klck** dabayein aur trusted, unlocked file chunein.
4. **Live theme → Theme clock on first lock → Apply live theme** chunein. Android mein **Lock screen** option mile toh use chunein. **Home + Lock** dono wallpapers badalta hai.
5. Phone lock karke jagayein. Wallpaper ke liye **Swipe session** start karna zaroori nahi hai. Agar Android unlock ke baad doosri lock screen aa rahi hai, toh KLCK app ka **Lock Screen** switch check karein.

## Petal kyun bana

Rose theme mein paper ke upar bada black clock tha. Phone wake karne par Android ka safed clock uske upar aa raha tha. Petal theme ko Android ke live wallpaper par draw karta hai. Isse theme ka time pehle frame mein hi aa sakta hai aur phone ki security Android sambhalta hai.

Bada system clock hide karne ka option ho toh use hide karke Rose ka clock rakhein. Agar phone ka bada clock hamesha dikhta hai toh Petal ka **Theme clock on first lock** off kar dein. Upar ka chhota system time ya date phone ke control mein hai.

## Kaise bana

Petal Java aur Android Canvas se bana hai. App file se images, fonts aur layer positions padhta hai. Uska formula engine supported expressions se time aur battery nikalta hai. Renderer design ko screen ke size par draw karta hai. Live wallpaper visible hone par time update hota hai. Ye sab phone par hota hai.

**Camera, Home aur Torch** optional hain. Sirf Torch on karne par camera permission maangi jaati hai. Petal PIN, password ya fingerprint data nahi leta.

## App ke andar kya edit kar sakte hain?

| Option | Kaam |
|---|---|
| **Select .klck** | Trusted preset chunein. Preview bada karke check karein. Imported theme se waapas Rose par jaane ke liye info button mein **Load Rose Paper** chunein. |
| **Still image / Live theme** | Sirf artwork lagayein ya live time aur battery waali theme chunein. |
| **Theme clock on first lock** | Rose mein on karne par theme ka clock dikhega aur theme ki dono dates hatengi. Off karne par Android ke bade clock ke liye jagah milegi. |
| **Shade** | Android ke white text ke peeche background ko dark karein. |
| **Formula Lab** | Text layer chunein. 24-hour clock ke liye `$df(HH:mm)$` ya battery ke liye `$bi(level)$%` try karein. Result dekh kar **Save formula** dabayein. **Restore original** se usi layer ka edit hatayein. |
| **Swipe session** | Auto, up, down, left ya right chunein. Camera, Home, Torch aur swipe feedback alag se on/off karein. **Try gesture** demo hai. **Start session** mein Android normal authentication sambhalta hai. |

[App icon aur screenshots](screens.md) mein har option dekh sakte hain. Original file change nahi hoti. Petal 2.2 mein layers drag karna, font file replace karna aur edited preset export karna available nahi hai.

## Licence

[Petal licence](../LICENSE) ke tahat koi bhi original app free mein use kar sakta hai. Bina badle app share karte waqt licence aur [font notices](../THIRD_PARTY_NOTICES.md) saath rakhein. App ke apne controls se theme edit karna free hai. Code, APK, icon ya branding badalne se pehle [maintainer ki likhit permission](../PERMISSIONS.md) zaroori hai.
