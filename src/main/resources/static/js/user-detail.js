const API_BASE = "/api";
const TEST_USER_ID = 1;

// 사용자 정보 조회
async function getUserDetail() {
    try {
        const response = await fetch(
            `${API_BASE}/users/${TEST_USER_ID}`
        );

        if (!response.ok) {
            throw new Error("사용자 정보를 불러오지 못했습니다.");
        }

        const user = await response.json();

        document.getElementById("userId").textContent = user.id ?? "-";
        document.getElementById("userEmail").textContent = user.email ?? "-";
        document.getElementById("userName").textContent = user.name ?? "-";

        await getEntitlement();

    } catch (error) {
        showUserResult(error.message, false);
    }
}