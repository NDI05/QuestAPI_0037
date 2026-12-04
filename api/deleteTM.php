<?php
require_once __DIR__ . '/koneks.php';
header('Content-Type: application/json; charset=utf-8');
if ($_SERVER['REQUEST_METHOD'] !== 'DELETE') { http_response_code(405); echo json_encode(['error' => 'Method not allowed']); exit; }
$id = filter_input(INPUT_GET, 'id', FILTER_VALIDATE_INT);
if (!$id || $id < 1) { http_response_code(400); echo json_encode(['error' => 'Invalid ID']); exit; }
$stmt = $conn->prepare('DELETE FROM teman WHERE id = ?');
$stmt->bind_param('i', $id);
$stmt->execute();
if ($stmt->affected_rows === 0) { http_response_code(404); echo json_encode(['error' => 'Data tidak ditemukan']); exit; }
echo json_encode(['message' => 'Data berhasil dihapus']);
