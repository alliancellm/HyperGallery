<?php
require_once '../config/database.php';

$email = $_POST['email'] ?? null;
$password = $_POST['password'] ?? null;

if (!$email || !$password) {
    http_response_code(400);
    echo json_encode(["status" => false, "message" => "Eksik parametre."]);
    exit();
}

$stmt = $db->prepare("SELECT * FROM users WHERE email = :email");
$stmt->execute(['email' => $email]);
$user = $stmt->fetch(PDO::FETCH_ASSOC);

if ($user && password_verify($password, $user['password'])) {
    // Her girişte tokenı yenileyelim (Güvenlik için)
    $new_token = bin2hex(random_bytes(32));
    $update = $db->prepare("UPDATE users SET api_token = :token WHERE id = :id");
    $update->execute(['token' => $new_token, 'id' => $user['id']]);

    echo json_encode([
        "status" => true,
        "message" => "Giriş başarılı.",
        "token" => $new_token,
        "username" => $user['username']
    ]);
} else {
    http_response_code(401);
    echo json_encode(["status" => false, "message" => "Hatalı email veya şifre."]);
}
?>