<?php
// Simple test for profile.php functionality
// This file will be removed after testing

echo "Testing Profile API...\n\n";

// Test data
$testToken = base64_encode("9:1769269167:student"); // Using student user ID 9
$baseUrl = "http://localhost/hivehub-backend/student/profile.php";

echo "1. Testing GET Profile...\n";
echo "Token: $testToken\n";
echo "URL: $baseUrl\n\n";

// Test GET request
$ch = curl_init();
curl_setopt($ch, CURLOPT_URL, $baseUrl);
curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
curl_setopt($ch, CURLOPT_HTTPHEADER, [
    'Authorization: Bearer ' . $testToken,
    'Content-Type: application/json'
]);

$response = curl_exec($ch);
$httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
curl_close($ch);

echo "GET Response (HTTP $httpCode):\n";
echo $response . "\n\n";

echo "2. Testing PUT Profile Update...\n";

// Test PUT request
$updateData = [
    'first_name' => 'John Updated',
    'last_name' => 'Student Updated',
    'college_name' => 'ABC University Updated',
    'department' => 'Computer Science Updated'
];

$ch = curl_init();
curl_setopt($ch, CURLOPT_URL, $baseUrl);
curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
curl_setopt($ch, CURLOPT_CUSTOMREQUEST, 'PUT');
curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($updateData));
curl_setopt($ch, CURLOPT_HTTPHEADER, [
    'Authorization: Bearer ' . $testToken,
    'Content-Type: application/json'
]);

$response = curl_exec($ch);
$httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
curl_close($ch);

echo "PUT Response (HTTP $httpCode):\n";
echo $response . "\n\n";

echo "3. Testing GET Profile after update...\n";

// Test GET again to see changes
$ch = curl_init();
curl_setopt($ch, CURLOPT_URL, $baseUrl);
curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
curl_setopt($ch, CURLOPT_HTTPHEADER, [
    'Authorization: Bearer ' . $testToken,
    'Content-Type: application/json'
]);

$response = curl_exec($ch);
$httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
curl_close($ch);

echo "GET Response after update (HTTP $httpCode):\n";
echo $response . "\n\n";

echo "Test completed!\n";
?>