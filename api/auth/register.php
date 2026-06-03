<?php
require_once '../config/database.php';

$username = $_POST['username'] ?? null;
$email = $_POST['email'] ?? null;
$password = $_POST['password'] ?? null;

if (!$username || !$email || !$password) {
    http_response_code(400);
    echo json_encode(["status" => false, "message" => "Eksik parametre girdiniz."]);
    exit();
}

try {
    // Email kontrolü
    $check = $db->prepare("SELECT id FROM users WHERE email = :email");
    $check->execute(['email' => $email]);
    if ($check->fetch()) {
        http_response_code(400);
        echo json_encode(["status" => false, "message" => "Bu email adresi zaten kayıtlı."]);
        exit();
    }

    // Kullanıcıyı kaydet
    $hashed_password = password_hash($password, PASSWORD_BCRYPT);
    $api_token = bin2hex(random_bytes(32)); // Güvenli token üretimi

    $stmt = $db->prepare("INSERT INTO users (username, email, password, api_token) VALUES (:username, :email, :password, :token)");
    $stmt->execute([
        'username' => $username,
        'email' => $email,
        'password' => $hashed_password,
        'token' => $api_token
    ]);

    echo json_encode([
        "status" => true,
        "message" => "Kayıt başarıyla tamamlandı.",
        "token" => $api_token,
        "username" => $username
    ]);

} catch (Exception $e) {
    http_response_code(500);
    echo json_encode(["status" => false, "message" => "Sistem hatası: " . $e->getMessage()]);
}
?>