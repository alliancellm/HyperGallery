<?php
require_once '../config/database.php';
$user = checkAuth($db);

$invite_code = $_POST['invite_code'] ?? null;

if (!$invite_code) {
    http_response_code(400);
    echo json_encode(["status" => false, "message" => "Davet kodu gerekli."]);
    exit();
}

// Grubu bul
$stmt = $db->prepare("SELECT id FROM g_groups WHERE invite_code = :code");
$stmt->execute(['code' => strtoupper($invite_code)]);
$group = $stmt->fetch(PDO::FETCH_ASSOC);

if (!$group) {
    http_response_code(404);
    echo json_encode(["status" => false, "message" => "Geçersiz davet kodu."]);
    exit();
}

try {
    // Gruba üye yap
    $join_stmt = $db->prepare("INSERT INTO group_members (group_id, user_id) VALUES (:group_id, :user_id)");
    $join_stmt->execute([
        'group_id' => $group['id'],
        'user_id' => $user['id']
    ]);

    echo json_encode(["status" => true, "message" => "Gruba başarıyla katıldınız.", "group_id" => $group['id']]);

} catch (PDOException $e) {
    if ($e->getCode() == 23000) {
        echo json_encode(["status" => false, "message" => "Zaten bu grubun üyesisiniz."]);
    } else {
        http_response_code(500);
        echo json_encode(["status" => false, "message" => "Sistem hatası: " . $e->getMessage()]);
    }
}
?>