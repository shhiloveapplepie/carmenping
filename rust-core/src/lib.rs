use jni::objects::{JClass};
use jni::sys::jstring;
use jni::JNIEnv;

#[no_mangle]
pub extern "system" fn Java_com_carmenping_nativecore_NativeBridge_nativeCoreVersion(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    env.new_string("Carmenping Rust Core 0.1.0")
        .expect("failed to allocate Java string")
        .into_raw()
}
