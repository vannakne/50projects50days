// PayWay Purchase API - Request Body Formation (JSON Format)
// JSR223 Preprocessor for JMeter HTTP Request POST Data
// ====================================================

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import groovy.json.JsonBuilder

// Configuration - Replace with your actual values
def API_KEY = "YOUR_API_KEY_PROVIDED_BY_ABA_BANK"
def MERCHANT_ID = "YOUR_MERCHANT_ID"

// Utility Functions
def generateHash(String data, String key) {
    Mac mac = Mac.getInstance("HmacSHA512")
    SecretKeySpec secretKey = new SecretKeySpec(key.getBytes("UTF-8"), "HmacSHA512")
    mac.init(secretKey)
    byte[] hashBytes = mac.doFinal(data.getBytes("UTF-8"))
    return Base64.getEncoder().encodeToString(hashBytes)
}

def getCurrentTimestamp() {
    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss")
    sdf.setTimeZone(TimeZone.getTimeZone("UTC"))
    return sdf.format(new Date())
}

def encodeBase64(String data) {
    return Base64.getEncoder().encodeToString(data.getBytes("UTF-8"))
}

def buildJsonObject(Map<String, Object> params) {
    def jsonBuilder = new JsonBuilder()
    def filteredParams = [:]
    
    // Only include non-null and non-empty values
    params.each { key, value ->
        if (value != null && !value.toString().isEmpty()) {
            filteredParams[key] = value
        }
    }
    
    jsonBuilder(filteredParams)
    return jsonBuilder.toString()
}

// Get test case selection (set this in User Defined Variables)
def testCase = vars.get("test_case") ?: "1"
def bodyReq = ""

switch(testCase) {
    
    // ==============================================
    // TEST CASE 1: Valid Minimal Request (Required fields only)
    // ==============================================
    case "1":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "10.00"
        
        // Hash generation with empty optional fields
        def b4hash = req_time + merchant_id + tran_id + amount + "" + "" + 
                     "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + ""
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 2: Valid Complete Request (All fields)
    // ==============================================
    case "2":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "25.50"
        def shipping = "2.50"
        def firstname = "John"
        def lastname = "Doe"
        def email = "john.doe@example.com"
        def phone = "+85512345678"
        def type = "purchase"
        def payment_option = "cards"
        def currency = "USD"
        def return_url = "https://yoursite.com/return"
        def cancel_url = "https://yoursite.com/cancel"
        def continue_success_url = "https://yoursite.com/success"
        def skip_success_page = "1"
        def lifetime = "1440"
        
        // Items array
        def itemsJson = '[{"name":"Product 1","quantity":1,"price":15.00},{"name":"Product 2","quantity":2,"price":5.00}]'
        def items = encodeBase64(itemsJson)
        
        // Custom fields
        def customFieldsJson = '{"order_id":"ORD123456","customer_type":"premium"}'
        def custom_fields = encodeBase64(customFieldsJson)
        
        // Return deeplink
        def returnDeeplinkJson = '{"ios_scheme":"myapp://payment/success","android_scheme":"myapp://payment/success"}'
        def return_deeplink = encodeBase64(returnDeeplinkJson)
        
        // Return params
        def returnParamsJson = '{"reference":"REF123","callback_data":"custom_data"}'
        def return_params = encodeBase64(returnParamsJson)
        
        def payout = ""
        def additional_params = ""
        def google_pay_token = ""
        
        def b4hash = req_time + merchant_id + tran_id + amount + items + shipping + 
                     firstname + lastname + email + phone + type + payment_option + 
                     return_url + cancel_url + continue_success_url + return_deeplink + 
                     currency + custom_fields + return_params + payout + lifetime + 
                     additional_params + google_pay_token + skip_success_page
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "shipping": shipping,
            "firstname": firstname,
            "lastname": lastname,
            "email": email,
            "phone": phone,
            "type": type,
            "payment_option": payment_option,
            "items": items,
            "currency": currency,
            "return_url": return_url,
            "cancel_url": cancel_url,
            "continue_success_url": continue_success_url,
            "return_deeplink": return_deeplink,
            "custom_fields": custom_fields,
            "return_params": return_params,
            "skip_success_page": skip_success_page,
            "lifetime": lifetime,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 3: Missing Required Field (req_time)
    // ==============================================
    case "3":
        def req_time = "" // Missing required field
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "10.00"
        def hash = "invalid_hash_missing_req_time"
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 4: Missing Required Field (merchant_id)
    // ==============================================
    case "4":
        def req_time = getCurrentTimestamp()
        def merchant_id = "" // Missing required field
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "10.00"
        def hash = "invalid_hash_missing_merchant_id"
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 5: Missing Required Field (tran_id)
    // ==============================================
    case "5":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "" // Missing required field
        def amount = "10.00"
        def hash = "invalid_hash_missing_tran_id"
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 6: Missing Required Field (amount)
    // ==============================================
    case "6":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "" // Missing required field
        def hash = "invalid_hash_missing_amount"
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 7: Invalid Data Types
    // ==============================================
    case "7":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "invalid_amount" // Should be numeric
        def shipping = "invalid_shipping" // Should be numeric
        def skip_success_page = "invalid_number" // Should be integer
        def lifetime = "invalid_lifetime" // Should be integer
        
        def b4hash = req_time + merchant_id + tran_id + amount + "" + shipping + 
                     "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + lifetime + "" + "" + skip_success_page
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "shipping": shipping,
            "skip_success_page": skip_success_page,
            "lifetime": lifetime,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 8: Field Length Validation Errors
    // ==============================================
    case "8":
        def req_time = getCurrentTimestamp()
        def merchant_id = "THIS_MERCHANT_ID_IS_TOO_LONG_EXCEEDS_30_CHARACTERS_LIMIT" // > 30 chars
        def tran_id = "THIS_TRANSACTION_ID_IS_TOO_LONG_FOR_THE_FIELD" // > 20 chars
        def amount = "10.00"
        def firstname = "THIS_FIRSTNAME_IS_WAY_TOO_LONG_TO_BE_ACCEPTED" // > 20 chars
        def lastname = "THIS_LASTNAME_IS_ALSO_WAY_TOO_LONG_TO_BE_ACCEPTED" // > 20 chars
        def email = "this.email.address.is.way.too.long.to.be.accepted.by.the.api@example.com" // > 50 chars
        def phone = "THIS_PHONE_NUMBER_IS_TOO_LONG_FOR_THE_FIELD" // > 20 chars
        
        def b4hash = req_time + merchant_id + tran_id + amount + "" + "" + 
                     firstname + lastname + email + phone + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + ""
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "firstname": firstname,
            "lastname": lastname,
            "email": email,
            "phone": phone,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 9: Invalid Payment Options
    // ==============================================
    case "9":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "15.00"
        def payment_option = "invalid_payment_method" // Invalid payment option
        def type = "invalid_type" // Invalid type
        
        def b4hash = req_time + merchant_id + tran_id + amount + "" + "" + 
                     "" + "" + "" + "" + type + payment_option + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + ""
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "payment_option": payment_option,
            "type": type,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 10: Invalid Currency
    // ==============================================
    case "10":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "100.00"
        def currency = "EUR" // Invalid currency (only KHR and USD supported)
        
        def b4hash = req_time + merchant_id + tran_id + amount + "" + "" + 
                     "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + currency + "" + "" + "" + "" + "" + "" + ""
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "currency": currency,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 11: Google Pay Integration (Valid)
    // ==============================================
    case "11":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "20.00"
        def payment_option = "google_pay"
        def google_pay_token = "sample_google_pay_token_123456789"
        
        def b4hash = req_time + merchant_id + tran_id + amount + "" + "" + 
                     "" + "" + "" + "" + "" + payment_option + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + google_pay_token + ""
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "payment_option": payment_option,
            "google_pay_token": google_pay_token,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 12: Google Pay Without Token (Invalid)
    // ==============================================
    case "12":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "20.00"
        def payment_option = "google_pay"
        def google_pay_token = "" // Missing required token for Google Pay
        
        def b4hash = req_time + merchant_id + tran_id + amount + "" + "" + 
                     "" + "" + "" + "" + "" + payment_option + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + google_pay_token + ""
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "payment_option": payment_option,
            "google_pay_token": google_pay_token,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 13: Lifetime Validation (Below Minimum)
    // ==============================================
    case "13":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "30.00"
        def lifetime = "2" // Below minimum of 3 minutes
        
        def b4hash = req_time + merchant_id + tran_id + amount + "" + "" + 
                     "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + lifetime + "" + "" + ""
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "lifetime": lifetime,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 14: Lifetime Validation (Above Maximum)
    // ==============================================
    case "14":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "30.00"
        def lifetime = "50000" // Above maximum of 30 days (43200 minutes)
        
        def b4hash = req_time + merchant_id + tran_id + amount + "" + "" + 
                     "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + lifetime + "" + "" + ""
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "lifetime": lifetime,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 15: Invalid Hash
    // ==============================================
    case "15":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "25.00"
        def hash = "invalid_hash_signature_test"
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 16: ABAPAY KHQR Deeplink
    // ==============================================
    case "16":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "35.00"
        def payment_option = "abapay_khqr_deeplink"
        
        def b4hash = req_time + merchant_id + tran_id + amount + "" + "" + 
                     "" + "" + "" + "" + "" + payment_option + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + ""
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "payment_option": payment_option,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 17: Pre-auth Transaction
    // ==============================================
    case "17":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "50.00"
        def type = "pre-auth"
        def payment_option = "cards" // Pre-auth supports cards, abapay, khqr
        
        def b4hash = req_time + merchant_id + tran_id + amount + "" + "" + 
                     "" + "" + "" + "" + type + payment_option + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + ""
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "type": type,
            "payment_option": payment_option,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 18: Large Items Array (Edge Case)
    // ==============================================
    case "18":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "100.00"
        
        // Create large items array near 500 character limit
        def largeItemsJson = '[{"name":"Product with very long name that takes up space","quantity":1,"price":25.00},{"name":"Another product with long name","quantity":2,"price":15.00},{"name":"Third product","quantity":1,"price":35.00},{"name":"Fourth product","quantity":3,"price":8.33}]'
        def items = encodeBase64(largeItemsJson)
        
        def b4hash = req_time + merchant_id + tran_id + amount + items + "" + 
                     "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + ""
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "items": items,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 19: WeChat Payment with Additional Params
    // ==============================================
    case "19":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "45.00"
        def payment_option = "wechat"
        
        def additionalParamsJson = '{"wechat_sub_appid":"wx1234567890abcdef","wechat_sub_openid":"openid_sample_123456"}'
        def additional_params = encodeBase64(additionalParamsJson)
        
        def b4hash = req_time + merchant_id + tran_id + amount + "" + "" + 
                     "" + "" + "" + "" + "" + payment_option + "" + "" + "" + "" + "" + "" + "" + "" + "" + additional_params + "" + ""
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "payment_option": payment_option,
            "additional_params": additional_params,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    // ==============================================
    // TEST CASE 20: Popup View Type with Mobile Deeplink
    // ==============================================
    case "20":
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "15.75"
        def view_type = "popup"
        
        // Return deeplink for mobile integration
        def returnDeeplinkJson = '{"ios_scheme":"myapp://payment/return","android_scheme":"myapp://payment/return"}'
        def return_deeplink = encodeBase64(returnDeeplinkJson)
        
        def b4hash = req_time + merchant_id + tran_id + amount + "" + "" + 
                     "" + "" + "" + "" + "" + "" + "" + "" + "" + return_deeplink + "" + "" + "" + "" + "" + "" + "" + ""
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "view_type": view_type,
            "return_deeplink": return_deeplink,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
        break
    
    default:
        log.error("Invalid test case: " + testCase)
        // Default to test case 1
        def req_time = getCurrentTimestamp()
        def merchant_id = MERCHANT_ID
        def tran_id = "TXN" + System.currentTimeMillis().toString().substring(7)
        def amount = "10.00"
        
        def b4hash = req_time + merchant_id + tran_id + amount + "" + "" + 
                     "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + "" + ""
        
        def hash = generateHash(b4hash, API_KEY)
        
        def params = [
            "req_time": req_time,
            "merchant_id": merchant_id,
            "tran_id": tran_id,
            "amount": amount,
            "hash": hash
        ]
        
        bodyReq = buildJsonObject(params)
}

// Set the complete request body as a JMeter variable
vars.put("bodyReq", bodyReq)

log.info("JSON request body formed for test case: " + testCase)
log.info("Body length: " + bodyReq.length() + " characters")
log.info("Body preview: " + (bodyReq.length() > 200 ? bodyReq.substring(0, 200) + "..." : bodyReq))