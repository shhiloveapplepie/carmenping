use jni::objects::{JObject};
use jni::sys::jstring;
use jni::JNIEnv;

#[no_mangle]
pub extern "system" fn Java_com_carmenping_nativecore_NativeBridge_nativeCoreVersion(
    mut env: JNIEnv,
    _this: JObject,
) -> jstring {
    match env.new_string("Carmenping Rust Core 0.1.0") {
        Ok(value) => value.into_raw(),
        Err(_) => std::ptr::null_mut(),
    }
}
