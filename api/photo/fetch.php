<?php
require_once '../config/database.php';
$user = checkAuth($db);

$group_id = $_GET['group_id'] ?? null;
$last_photo_id = $_GET['last_photo_id'] ?? 0; // Android'in elindeki en son fotoğraf id'si

if (!$group_id) {
    http_response_code(400);
    echo json_encode(["status" => false, "message" => "Grup ID belirtilmelidir."]);
    exit();
}

// Kullanıcı grubun üyesi mi?
$check = $db->prepare("SELECT id FROM group_members WHERE group_id = :group_id AND user_id = :user_id");
$check->execute(['group_id' => $group_id, 'user_id' => $user['id']]);
if (!$check->fetch()) {
    http_response_code(403);
    echo json_encode(["status" => false, "message" => "Bu grubun verilerine erişim yetkiniz yok."]);
    exit();
}

// Sadece cihazda olmayan yeni fotoğrafları çek
$stmt = $db->prepare("SELECT p.id, p.file_path, p.uploaded_at, u.username as uploaded_by 
                      FROM photos p 
                      JOIN users u ON p.user_id = u.id 
                      WHERE p.group_id = :group_id AND p.id > :last_id 
                      ORDER BY p.id ASC");
$stmt->execute([
    'group_id' => $group_id,
    'last_id' => $last_photo_id
]);

$new_photos = $stmt->fetchAll(PDO::FETCH_ASSOC);

echo json_encode([
    "status" => true,
    "count" => count($new_photos),
    "photos" => $new_photos
]);
?>