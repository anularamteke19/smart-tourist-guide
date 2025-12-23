<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Universal Language Translator</title>
  <link href="https://fonts.googleapis.com/css2?family=Montserrat:wght@400;600;700&display=swap" rel="stylesheet">
  <style>
    body {
      font-family: 'Montserrat', sans-serif;
      background: #fdfdfd; /* clean light background */
      margin: 0;
      padding: 0;
      display: flex;
      justify-content: center;
      align-items: center;
      min-height: 100vh;
    }
    .translator-box {
      background: #ffffff;
      padding: 30px;
      border-radius: 14px;
      border: 2px solid #e0e0e0;
      box-shadow: 0 6px 18px rgba(0,0,0,0.1);
      width: 700px;
      max-width: 95%;
      text-align: center;
    }
    h2 {
      font-weight: 700;
      color: #222;
      margin-bottom: 20px;
      font-size: 24px;
    }
    label {
      font-weight: 600;
      display: block;
      margin: 15px 0 6px;
      color: #444;
      text-align: left;
    }
    textarea {
      width: 100%;
      height: 120px;
      padding: 12px;
      font-size: 15px;
      border-radius: 8px;
      border: 1px solid #bbb;
      resize: none;
      margin-bottom: 12px;
      transition: border 0.3s;
    }
    textarea:focus {
      border-color: #673ab7; /* purple highlight */
      outline: none;
    }
    select {
      padding: 10px 14px;
      margin: 8px 0 15px;
      font-size: 15px;
      border-radius: 8px;
      border: 1px solid #bbb;
      background: #fafafa;
      width: 100%;
      cursor: pointer;
    }
    select:focus {
      border-color: #673ab7;
      outline: none;
    }
    .btn-row {
      display: flex;
      justify-content: center;
      gap: 10px;
      flex-wrap: wrap;
      margin-top: 10px;
    }
    button {
      padding: 12px 18px;
      font-size: 15px;
      border-radius: 8px;
      border: none;
      font-weight: 600;
      color: white;
      cursor: pointer;
      transition: transform 0.2s ease, background 0.3s;
    }
    button:hover {
      transform: translateY(-2px);
    }
    .btn-green { background: #4caf50; }
    .btn-green:hover { background: #43a047; }
    .btn-orange { background: #ff7043; }
    .btn-orange:hover { background: #e45b2e; }
    .btn-blue { background: #2196f3; }
    .btn-blue:hover { background: #1976d2; }
    .btn-purple { background: #673ab7; }
    .btn-purple:hover { background: #5e35b1; }
    .output {
      background: #fafafa;
      padding: 18px;
      margin-top: 18px;
      border-radius: 8px;
      border: 1.5px solid #ddd;
      min-height: 90px;
      font-size: 16px;
      font-weight: 600;
      text-align: left;
    }
  </style>
</head>
<body>
  <div class="translator-box">
    <h2><b>Universal Language Translator</b></h2>

    <label for="inputLang"><b>Input Language:</b></label>
    <select id="inputLang">
      <option value="en">English</option>
      <option value="hi">Hindi</option>
      <option value="mr">Marathi</option>
      <option value="bn">Bengali</option>
      <option value="ta">Tamil</option>
      <option value="te">Telugu</option>
      <option value="pa">Punjabi</option>
      <option value="gu">Gujarati</option>
      <option value="kn">Kannada</option>
      <option value="ml">Malayalam</option>
      <option value="or">Odia</option>
      <option value="as">Assamese</option>
      <option value="ur">Urdu</option>
    </select>

    <textarea id="inputText" placeholder="Type or Speak here..."></textarea>
    
    <div class="btn-row">
      <button class="btn-orange" onclick="startSpeechRecognition()"> Speak</button>
    </div>

    <label for="targetLang"><b>Translate To:</b></label>
    <select id="targetLang">
      <!-- Indian Languages -->
      <option value="en">English</option>
      <option value="hi">Hindi</option>
      <option value="mr">Marathi</option>
      <option value="bn">Bengali</option>
      <option value="ta">Tamil</option>
      <option value="te">Telugu</option>
      <option value="pa">Punjabi</option>
      <option value="gu">Gujarati</option>
      <option value="kn">Kannada</option>
      <option value="ml">Malayalam</option>
      <option value="or">Odia</option>
      <option value="as">Assamese</option>
      <option value="ur">Urdu</option>
      <!-- International Languages -->
      <option value="fr">French</option>
      <option value="es">Spanish</option>
      <option value="de">German</option>
      <option value="ja">Japanese</option>
      <option value="zh">Chinese</option>
      <option value="ru">Russian</option>
      <option value="ar">Arabic</option>
    </select>

    <div class="btn-row">
      <button class="btn-green" onclick="translateText()"> Translate</button>
      <button class="btn-blue" onclick="translateAndSpeak()"> Voice Translate</button>
      <button class="btn-purple" onclick="document.getElementById('inputText').value=''; document.getElementById('outputText').innerText='';"> Clear</button>
    </div>

    <div class="output" id="outputText"><b>Translation will appear here...</b></div>
  </div>

  <script>
    // Map short codes to better locale codes for SpeechRecognition
    const localeMap = {
      en: "en-US",
      hi: "hi-IN",
      mr: "mr-IN",
      bn: "bn-IN",
      ta: "ta-IN",
      te: "te-IN",
      pa: "pa-IN",
      gu: "gu-IN",
      kn: "kn-IN",
      ml: "ml-IN",
      or: "or-IN",
      as: "as-IN",
      ur: "ur-IN"
    };

    function startSpeechRecognition() {
      let inputLang = document.getElementById("inputLang").value;
      const recognition = new (window.SpeechRecognition || window.webkitSpeechRecognition)();
      recognition.lang = localeMap[inputLang] || "en-US";
      recognition.interimResults = false;

      recognition.onresult = (event) => {
        const transcript = event.results[0][0].transcript;
        document.getElementById("inputText").value = transcript;
      };

      recognition.start();
    }

    async function translateText() {
      let text = document.getElementById("inputText").value;
      let inputLang = document.getElementById("inputLang").value;
      let targetLang = document.getElementById("targetLang").value;

      if (!text.trim()) return;

      const res = await fetch(
        "https://translate.googleapis.com/translate_a/single?client=gtx&sl=" 
        + inputLang + "&tl=" + targetLang + "&dt=t&q=" + encodeURIComponent(text)
      );

      const data = await res.json();
      const translatedText = data[0][0][0];

      document.getElementById("outputText").innerText = translatedText;
    }

    async function translateAndSpeak() {
      let text = document.getElementById("inputText").value;
      let inputLang = document.getElementById("inputLang").value;
      let targetLang = document.getElementById("targetLang").value;

      if (!text.trim()) return;

      const res = await fetch(
        "https://translate.googleapis.com/translate_a/single?client=gtx&sl=" 
        + inputLang + "&tl=" + targetLang + "&dt=t&q=" + encodeURIComponent(text)
      );

      const data = await res.json();
      const translatedText = data[0][0][0];

      document.getElementById("outputText").innerText = translatedText;

      const utterance = new SpeechSynthesisUtterance(translatedText);
      utterance.lang = targetLang;
      speechSynthesis.speak(utterance);
    }
  </script>
</body>
</html>
