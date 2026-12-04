<?php
require_once __DIR__ . '/koneks.php';
header('Content-Type: application/json; charset=utf-8');
if ($_SERVER['REQUEST_METHOD'] !== 'PUT') { http_response_code(405); echo json_encode(['error' => 'Method not allowed']); exit; }
$id = filter_input(INPUT_GET, 'id', FILTER_VALIDATE_INT);
$data = json_decode(file_get_contents('php://input'), true);
if (!$id || $id < 1 || !is_array($data)) { http_response_code(400); echo json_encode(['error' => 'Invalid request']); exit; }
$nama = trim($data['nama'] ?? '');
$alamat = trim($data['alamat'] ?? '');
$telpon = trim($data['telpon'] ?? '');
if ($nama === '' || $alamat === '' || $telpon === '') { http_response_code(400); echo json_encode(['error' => 'Data tidak boleh kosong']); exit; }
$stmt = $conn->prepare('UPDATE teman SET nama = ?, alamat = ?, telpon = ? WHERE id = ?');
$stmt->bind_param('sssi', $nama, $alamat, $telpon, $id);
$stmt->execute();
if ($stmt->affected_rows === 0) {
    $check = $conn->prepare('SELECT id FROM teman WHERE id = ?');
    $check->bind_param('i', $id);
    $check->execute();
    if (!$check->get_result()->fetch_assoc()) { http_response_code(404); echo json_encode(['error' => 'Data tidak ditemukan']); exit; }
}
echo json_encode(['message' => 'Data berhasil di-update']);
