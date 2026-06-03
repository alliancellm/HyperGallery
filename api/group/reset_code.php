<?php
require_once '../config/database.php';
$user = checkAuth($db);

$group_id = $_POST['group_id'] ?? null;

if (!$group_id) {
    http_response_code(400);
    echo json_encode(["status" => false, "message" => "Grup ID gerekli."]);
    exit();
}

// İstek atan kişi grubun admini mi kontrol et
$stmt = $db->prepare("SELECT admin_id FROM g_groups WHERE id = :group_id");
$stmt->execute(['group_id' => $group_id]);
$group = $stmt->fetch(PDO::FETCH_ASSOC);

if (!$group || $group['admin_id'] != $user['id']) {
    http_response_code(403);
    echo json_encode(["status" => false, "message" => "Bu işlem için yetkiniz yok."]);
    exit();
}

// Yeni kod üret ve güncelle
$new_code = strtoupper(substr(md5(uniqid(mt_rand(), true)), 0, 6));
$update = $db->prepare("UPDATE g_groups SET invite_code = :code WHERE id = :group_id");
$update->execute(['code' => $new_code, 'group_id' => $group_id]);

echo json_encode(["status" => true, "message" => "Davet kodu yenilendi.", "new_invite_code" => $new_code]);
?>