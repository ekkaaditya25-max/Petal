# Petal kaise use karein

**[Petal 2.4 preview download karein](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.4.0-preview.1/Petal-2.4.apk)** · [Checksum](../downloads/Petal-2.4.apk.sha256) · [Release list](https://github.com/ekkaaditya25-max/Petal/releases)

[Poora 2.4 pack](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.4.0-preview.1/Petal-2.4-Pack.zip) · [Source code](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.4.0-preview.1/Petal-2.4-Source.zip) · [Privacy aur licences](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.4.0-preview.1/Petal-2.4-Privacy-and-Licences.html)

**Petal kya karta hai?** Petal ek offline Android app hai. Apne phone ke lock screen par Rose Paper ya apna preset laga sakte hain. Formula Lab se ghadi ka format aur text badal sakte hain. Original file waise hi rehti hai. App bina account, ads aur subscription ke chalta hai.

**Kaunsa download chunein?** Sirf install karna hai toh upar 3.5 MiB ka APK chunein. Examples, source, licence aur computer ke liye ADB tool bhi chahiye toh poora pack lein. Wallpaper ke liye Shizuku ya ADB ki zaroorat nahi hai. Preview ki testing simulated Android 16 par hui hai. Asli device par first wake aur system date ka result alag ho sakta hai.

Stable version · **[Petal 2.2 APK](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.2.0/Petal-2.2.apk)** · [Share karne ke liye ZIP](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.2.0/Petal-2.2-Share.zip) · [Illustrated PDF](https://github.com/ekkaaditya25-max/Petal/releases/download/v2.2.0/Petal-2.2-Blueprint.pdf) · [First-lock guide](first-lock-hinglish.pdf) · [App ka blueprint](blueprint.md)

Petal Android 9 ya uske baad ke versions ke liye free hai. Iske liye account, subscription ya KLCK app install karna zaroori nahi hai.

## Download aur setup

1. Petal 2.4 preview ke liye upar diya pehla download link chunein. Stable version ke liye Petal 2.2 ka link hai.
2. [Signature aur checksum](../SECURITY.md) verify karke Android installer ke steps follow karein. Purane signed Petal 2.2 ke upar update kar sakte hain.
3. **Rose Paper V2** pehle se included hai. Apni theme ke liye **Import preset** dabayein aur trusted, unlocked file chunein.
4. **Live theme → Theme clock on first lock → Apply live theme** chunein. Android mein **Lock screen** option mile toh use chunein. **Home + Lock** dono wallpapers badalta hai.
5. Phone lock karke jagayein. Wallpaper ke liye **Swipe session** start karna zaroori nahi hai. Agar Android unlock ke baad doosri lock screen aa rahi hai, toh KLCK app ka **Lock Screen** switch check karein.

## Privacy aur help

Pehli baar chhoti guide khulegi. Skip kar sakte hain. Upar info icon ya neeche **Privacy, terms & support** se privacy policy, data safety, terms, Petal licence aur library licences bina Internet padh sakte hain. **Clock, shortcuts & preset details** mein current preset ka SHA-256 aur Rose Paper par lautne ka option hai.

**Data controls** mein diagnostics pehle se off hain. On karne par sirf phone par counts save hote hain. Off karne se counts delete ho jaate hain. **Clear unused imports** purani private copies aur unke edits hatata hai. Pehle confirmation milta hai. Selected theme, pending preview, active wallpaper aur original files bache rahenge.

[GitHub Issues](https://github.com/ekkaaditya25-max/Petal/issues) public hai. Petal koi report upload nahi karta. Personal details ya private screenshots post na karein.

## Is preview mein kya naya hai

**Import preset** se ek unlocked KLCK, KLWP, KWGT, KOMP ya KWCH file chunein. Petal original file ko sirf padhta hai. Info mein nayi file ka SHA-256 dikhega. Badi preview mein **Source** tab milega jab file mein author ka thumbnail ho. Edits app ke andar alag save hote hain. Har formula, font aur animation ka same dikhna guaranteed nahi hai.

Widgets, components aur watches ko phone wallpaper par dikhane ke liye **Layout** kholein. Ye launcher widget ya Wear OS installation nahi hai. **System** optional hai. [Shizuku aur ADB guide](system-controls.md) mein settings aur restore ka tareeka hai.

## Petal kyun bana

Rose theme mein paper ke upar bada black clock tha. Phone wake karne par Android ka safed clock uske upar aa raha tha. Petal theme ko Android ke live wallpaper par draw karta hai. Isse theme ka time pehle frame mein hi aa sakta hai aur phone ki security Android sambhalta hai.

Bada system clock hide karne ka option ho toh use hide karke Rose ka clock rakhein. Agar phone ka bada clock hamesha dikhta hai toh Petal ka **Theme clock on first lock** off kar dein. Upar ka chhota system time ya date phone ke control mein hai.

## Kaise bana

Petal Java aur Android Canvas se bana hai. App file se images, fonts aur layer positions padhta hai. Uska formula engine supported expressions se time aur battery nikalta hai. Renderer design ko screen ke size par draw karta hai. Live wallpaper visible hone par time update hota hai. Ye sab phone par hota hai.

**Camera, Home aur Torch** optional hain. Sirf Torch on karne par camera permission maangi jaati hai. Petal PIN, password ya fingerprint data nahi leta.

## App ke andar kya edit kar sakte hain?

| Option | Kaam |
|---|---|
| **Import preset** | Trusted preset chunein. Preview bada karke check karein. Imported theme se waapas Rose par jaane ke liye info button → **Clock, shortcuts & preset details → Load Rose Paper** chunein. |
| **Still image / Live theme** | Sirf artwork lagayein ya live time aur battery waali theme chunein. |
| **Theme clock on first lock** | Rose mein on karne par theme ka clock dikhega aur theme ki dono dates hatengi. Off karne par Android ke bade clock ke liye jagah milegi. |
| **Shade** | Android ke white text ke peeche background ko dark karein. |
| **Formula Lab** | Text layer chunein. 24-hour clock ke liye `$df(HH:mm)$` ya battery ke liye `$bi(level)$%` try karein. Result dekh kar **Save formula** dabayein. **Restore original** se usi layer ka edit hatayein. |
| **Swipe session** | Auto, up, down, left ya right chunein. Camera, Home, Torch aur swipe feedback alag se on/off karein. **Try gesture** demo hai. **Start session** mein Android normal authentication sambhalta hai. |

[App icon aur screenshots](screens.md) mein har option dekh sakte hain. Original file change nahi hoti. Petal 2.4 mein layers drag karna, font file replace karna aur edited preset export karna available nahi hai.

## Licence

[Petal licence](../LICENSE) ke tahat koi bhi original app free mein use kar sakta hai. Bina badle app share karte waqt licence aur [font notices](../THIRD_PARTY_NOTICES.md) saath rakhein. App ke apne controls se theme edit karna free hai. Code, APK, icon ya branding badalne se pehle [maintainer ki likhit permission](../PERMISSIONS.md) zaroori hai.
