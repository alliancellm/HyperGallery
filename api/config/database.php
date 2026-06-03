<?php
// api/config/database.php

header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Headers: Content-Type, Authorization, X-Requested-With");
header("Content-Type: application/json; charset=UTF-8");

// Konfigürasyon dosyasının yolunu belirle
$config_file = __DIR__ . '/config.local.php';

// Dosya var mı kontrol et, yoksa hata dön (Sunucu patlamasın)
if (!file_exists($config_file)) {
    http_response_code(500);
    echo json_encode(["status" => false, "message" => "Sistem hatası: Konfigürasyon dosyası eksik."]);
    exit();
}

// Ayarları dizi olarak içe aktar
$config = require $config_file;

$host     = $config['host'] ?? null;
$db_name  = $config['db_name'] ?? null;
$username = $config['username'] ?? null;
$password = $config['password'] ?? null;

try {
    $db = new PDO("mysql:host=" . $host . ";dbname=" . $db_name . ";charset=utf8", $username, $password);
    $db->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
} catch(PDOException $exception) {
    http_response_code(500);
    echo json_encode(["status" => false, "message" => "Veritabanı bağlantı hatası: " . $exception->getMessage()]);
    exit();
}

// Token doğrulama fonksiyonu
function checkAuth($db) {
    $token = $_POST['token'] ?? $_GET['token'] ?? null;
    
    if (!$token) {
        http_response_code(401);
        echo json_encode(["status" => false, "message" => "Yetkilendirme tokenı bulunamadı."]);
        exit();
    }

    $stmt = $db->prepare("SELECT id, username FROM users WHERE api_token = :token");
    $stmt->execute(['token' => $token]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$user) {
        http_response_code(401);
        echo json_encode(["status" => false, "message" => "Geçersiz veya süresi dolmuş token."]);
        exit();
    }

    return $user;
}
?>