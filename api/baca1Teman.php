<?php
require_once __DIR__ . '/koneks.php';
header('Content-Type: application/json; charset=utf-8');
$id = filter_input(INPUT_GET, 'id', FILTER_VALIDATE_INT);
if (!$id || $id < 1) { http_response_code(400); echo json_encode(['error' => 'Invalid ID']); exit; }
$stmt = $conn->prepare('SELECT id, nama, alamat, telpon FROM teman WHERE id = ?');
$stmt->bind_param('i', $id);
$stmt->execute();
$row = $stmt->get_result()->fetch_assoc();
if (!$row) { http_response_code(404); echo json_encode(['error' => 'Data tidak ditemukan']); exit; }
echo json_encode($row);
