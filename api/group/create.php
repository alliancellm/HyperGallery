<?php
require_once '../config/database.php';
$user = checkAuth($db); // Token kontrolü

$group_name = $_POST['group_name'] ?? null;

if (!$group_name) {
    http_response_code(400);
    echo json_encode(["status" => false, "message" => "Grup adı boş olamaz."]);
    exit();
}

// Benzersiz 6 haneli kod üretme fonksiyonu
function generateInviteCode() {
    return strtoupper(substr(md5(uniqid(mt_rand(), true)), 0, 6));
}

$invite_code = generateInviteCode();

try {
    $db->beginTransaction();

    // 1. Grubu oluştur
    $stmt = $db->prepare("INSERT INTO g_groups (group_name, invite_code, admin_id) VALUES (:name, :code, :admin_id)");
    $stmt->execute([
        'name' => $group_name,
        'code' => $invite_code,
        'admin_id' => $user['id']
    ]);
    $group_id = $db->lastInsertId();

    // 2. Oluşturan kişiyi üye olarak ekle
    $member_stmt = $db->prepare("INSERT INTO group_members (group_id, user_id) VALUES (:group_id, :user_id)");
    $member_stmt->execute([
        'group_id' => $group_id,
        'user_id' => $user['id']
    ]);

    $db->commit();
    echo json_encode([
        "status" => true,
        "message" => "Grup başarıyla oluşturuldu.",
        "group_id" => $group_id,
        "invite_code" => $invite_code
    ]);

} catch (Exception $e) {
    $db->rollBack();
    http_response_code(500);
    echo json_encode(["status" => false, "message" => "Grup oluşturulamadı: " . $e->getMessage()]);
}
?>