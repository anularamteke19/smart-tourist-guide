<?php
if ($_SERVER["REQUEST_METHOD"] == "POST") {
    $text = $_POST["text"];
    $targetLang = $_POST["lang"];

    // Google Translate API (using unofficial endpoint)
    $url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=" . urlencode($targetLang) . "&dt=t&q=" . urlencode($text);

    $response = file_get_contents($url);
    $result = json_decode($response);

    $translatedText = $result[0][0][0];
}
?>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Translation Result</title>
  <style>
    body {
      font-family: Arial, sans-serif;
      background: #f5f5f5;
      display: flex;
      justify-content: center;
      align-items: center;
      height: 100vh;
    }
    .container {
      background: #fff;
      padding: 30px;
      border-radius: 12px;
      box-shadow: 0 4px 12px rgba(0,0,0,0.2);
      width: 500px;
      text-align: center;
    }
    .result-box {
      margin-top: 20px;
      padding: 15px;
      background: #f0f0f0;
      border-radius: 8px;
      font-size: 18px;
    }
    a {
      display: inline-block;
      margin-top: 20px;
      text-decoration: none;
      padding: 10px 20px;
      background: #4CAF50;
      color: white;
      border-radius: 8px;
    }
  </style>
</head>
<body>
  <div class="container">
    <h2>Translation Result</h2>
    <div class="result-box">
      <?php echo htmlspecialchars($translatedText); ?>
    </div>
    <a href="translator.jsp">Translate Again</a>
  </div>
</body>
</html>
