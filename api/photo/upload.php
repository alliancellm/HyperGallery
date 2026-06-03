<?php
require_once '../config/database.php';
$user = checkAuth($db);

$group_id = $_POST['group_id'] ?? null;
$photo = $_FILES['photo'] ?? null;

if (!$group_id || !$photo) {
    http_response_code(400);
    echo json_encode(["status" => false, "message" => "Eksik veri veya dosya."]);
    exit();
}

// Kullanıcı gerçekten bu grubun üyesi mi?
$check = $db->prepare("SELECT id FROM group_members WHERE group_id = :group_id AND user_id = :user_id");
$check->execute(['group_id' => $group_id, 'user_id' => $user['id']]);
if (!$check->fetch()) {
    http_response_code(403);
    echo json_encode(["status" => false, "message" => "Bu gruba fotoğraf yükleme yetkiniz yok."]);
    exit();
}

// Dosya kontrolü ve isimlendirme
$target_dir = "../uploads/";
$file_extension = strtolower(pathinfo($photo["name"], PATHINFO_EXTENSION));
$allowed_types = ["jpg", "jpeg", "png"];

if (!in_array($file_extension, $allowed_types)) {
    http_response_code(400);
    echo json_encode(["status" => false, "message" => "Sadece JPG, JPEG ve PNG formatları desteklenir."]);
    exit();
}

$check_mime = getimagesize($photo["tmp_name"]);
if($check_mime === false) {
    http_response_code(400);
    echo json_encode(["status" => false, "message" => "Yüklenen dosya gerçek bir görsel değil."]);
    exit();
}

// Çakışmayı önlemek için benzersiz isim üretelim
$new_file_name = uniqid("IMG_", true) . '.' . $file_extension;
$target_file = $target_dir . $new_file_name;

if (move_uploaded_file($photo["tmp_name"], $target_file)) {
    // Veritabanına kaydet (Android tarafı tam URL'e erişebilsin diye dosya yolunu kaydediyoruz)
    // Not: Sunucu alan adını kendi sitene göre revize edebilirsin, dinamik olsun diye bağımsız kaydettik
    $db_path = "uploads/" . $new_file_name;

    $stmt = $db->prepare("INSERT INTO photos (group_id, user_id, file_path) VALUES (:group_id, :user_id, :path)");
    $stmt->execute([
        'group_id' => $group_id,
        'user_id' => $user['id'],
        'path' => $db_path
    ]);

    echo json_encode(["status" => true, "message" => "Fotoğraf başarıyla yüklendi.", "file_path" => $db_path]);
} else {
    http_response_code(500);
    echo json_encode(["status" => false, "message" => "Dosya sunucuya yazılırken hata oluştu."]);
}
?>