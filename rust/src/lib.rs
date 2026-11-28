use std::ffi::c_void;

fn next_distance(current: i32, min: i32, max: i32, fps: i32, low_fps: i32, recovery_fps: i32) -> i32 {
    let lower = min.max(1);
    let upper = max.max(lower);
    let clamped = current.clamp(lower, upper);
    if fps > 0 && fps < low_fps {
        clamped.saturating_sub(2).max(lower)
    } else if fps >= recovery_fps {
        clamped.saturating_add(1).min(upper)
    } else {
        clamped
    }
}

#[no_mangle]
pub extern "system" fn Java_com_dika_framesentry_nativebridge_NativeBridge_nativeNextDistance(
    _env: *mut c_void,
    _class: *mut c_void,
    current: i32,
    min: i32,
    max: i32,
    fps: i32,
    low_fps: i32,
    recovery_fps: i32,
) -> i32 {
    next_distance(current, min, max, fps, low_fps, recovery_fps)
}

#[cfg(test)]
mod tests {
    use super::next_distance;

    const MIN: i32 = 4;
    const MAX: i32 = 16;
    const LOW_FPS: i32 = 45;
    const RECOVERY_FPS: i32 = 58;

    #[test]
    fn lowers_two_chunks_below_low_fps_threshold() {
        assert_eq!(next_distance(12, MIN, MAX, 44, LOW_FPS, RECOVERY_FPS), 10);
    }

    #[test]
    fn does_not_lower_at_low_fps_threshold() {
        assert_eq!(next_distance(12, MIN, MAX, 45, LOW_FPS, RECOVERY_FPS), 12);
    }

    #[test]
    fn does_not_recover_below_recovery_threshold() {
        assert_eq!(next_distance(12, MIN, MAX, 57, LOW_FPS, RECOVERY_FPS), 12);
    }

    #[test]
    fn recovers_one_chunk_at_recovery_threshold() {
        assert_eq!(next_distance(12, MIN, MAX, 58, LOW_FPS, RECOVERY_FPS), 13);
    }

    #[test]
    fn respects_minimum_and_ceiling() {
        assert_eq!(next_distance(5, MIN, MAX, 20, LOW_FPS, RECOVERY_FPS), MIN);
        assert_eq!(next_distance(16, MIN, MAX, 90, LOW_FPS, RECOVERY_FPS), MAX);
    }

    #[test]
    fn ignores_unavailable_fps_and_normal_range() {
        assert_eq!(next_distance(12, MIN, MAX, 0, LOW_FPS, RECOVERY_FPS), 12);
        assert_eq!(next_distance(12, MIN, MAX, 50, LOW_FPS, RECOVERY_FPS), 12);
    }
}
