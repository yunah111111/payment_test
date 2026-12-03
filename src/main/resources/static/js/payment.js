const API_BASE = "/api";

const TEST_USER_ID = 1;
const PRICE = 10000;
const ORDER_NAME = "30일 이용권";

let currentPaymentId = null;
let currentProvider = null;

// 화면 결과 표시
function showResult(message, success = true) {
    const result = document.getElementById("paymentResult");

    result.classList.remove("hidden");
    result.className = success
        ? "rounded-xl p-4 text-sm bg-green-50 text-green-700"
        : "rounded-xl p-4 text-sm bg-red-50 text-red-700";

    result.textContent = message;
}

// API 요청 공통 처리
async function requestApi(url, options = {}) {
    const response = await fetch(`${API_BASE}${url}`, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            ...options.headers
        }
    });

    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
        throw new Error(
            typeof data === "string"
                ? data
                : data.message || "요청 처리에 실패했습니다."
        );
    }

    return data;
}

// 결제 준비
async function preparePayment(provider) {
    try {
        const data = await requestApi("/payments/prepare", {
            method: "POST",
            body: JSON.stringify({
                orderName: ORDER_NAME,
                amount: PRICE,
                provider: provider
            })
        });

        currentPaymentId = data.paymentId;
        currentProvider = provider;

        await requestPortOnePayment(data);

    } catch (error) {
        showResult(error.message, false);
    }
}

// PortOne 결제창 요청
async function requestPortOnePayment(data) {
    try {
        const response = await PortOne.requestPayment({
            storeId: data.storeId,
            channelKey: data.channelKey,
            paymentId: data.paymentId,
            orderName: data.orderName,
            totalAmount: data.amount,
            currency: "CURRENCY_KRW",
            payMethod: "EASY_PAY"
        });

        if (response && response.code) {
            showResult(
                response.message || "결제가 취소되었거나 실패했습니다.",
                false
            );
            return;
        }

        currentPaymentId = data.paymentId;

        showResult("결제창 응답을 받았습니다. 서버에서 결제 정보를 확인합니다.");

        await completePayment();

    } catch (error) {
        showResult(
            error.message || "결제창 요청 중 오류가 발생했습니다.",
            false
        );
    }
}

// 서버 결제 승인 확인
async function completePayment() {
    if (!currentPaymentId) {
        showResult("먼저 결제를 진행해 주세요.", false);
        return;
    }

    try {
        const data = await requestApi("/payments/complete", {
            method: "POST",
            body: JSON.stringify({
                paymentId: currentPaymentId
            })
        });

        showResult(
            typeof data === "string"
                ? data
                : "결제 승인 확인이 완료되었습니다."
        );

    } catch (error) {
        showResult(error.message, false);
    }
}

// 결제 취소
async function cancelPayment() {
    if (!currentPaymentId) {
        showResult("취소할 결제 정보가 없습니다.", false);
        return;
    }

    showResult("현재 결제 취소 API가 백엔드에 구현되어 있지 않습니다.", false);
}

// 전액 환불
async function refundPayment() {
    if (!currentPaymentId) {
        showResult("환불할 결제 정보가 없습니다.", false);
        return;
    }

    const reason = document.getElementById("refundReason").value.trim();

    if (!reason) {
        showResult("환불 사유를 입력해 주세요.", false);
        return;
    }

    try {
        const requestKey = crypto.randomUUID();

        const data = await requestApi(
            `/payments/${encodeURIComponent(currentPaymentId)}/refund?reason=${encodeURIComponent(reason)}`,
            {
                method: "POST",
                headers: {
                    "Idempotency-Key": requestKey
                }
            }
        );

        showResult(
            typeof data === "string"
                ? data
                : "환불 요청을 처리했습니다."
        );

    } catch (error) {
        showResult(error.message, false);
    }
}

// 이용권 조회
async function getEntitlement() {
    try {
        const data = await requestApi("/entitlements");

        const result = document.getElementById("entitlementResult");

        result.classList.remove("hidden");
        result.textContent = JSON.stringify(data, null, 2);

    } catch (error) {
        showResult(error.message, false);
    }
}

// 버튼 이벤트 연결
document.addEventListener("DOMContentLoaded", () => {
    document.getElementById("tossPayButton")
        .addEventListener("click", () => preparePayment("TOSS"));

    document.getElementById("kakaoPayButton")
        .addEventListener("click", () => preparePayment("KAKAO"));

    document.getElementById("completePaymentButton")
        .addEventListener("click", completePayment);

    document.getElementById("cancelPaymentButton")
        .addEventListener("click", cancelPayment);

    document.getElementById("refundButton")
        .addEventListener("click", refundPayment);

    document.getElementById("entitlementButton")
        .addEventListener("click", getEntitlement);
});
