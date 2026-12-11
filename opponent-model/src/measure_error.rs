/// Why not: 理由ごとに別の型にせず LearnError と同じ形にしたのは、
/// 測れない理由が増えても、呼ぶ側の型を変えずに済むようにするため。
#[derive(Debug)]
pub struct MeasureError(MeasureErrorKind);

impl MeasureError {
    pub(crate) fn no_events_with_room_to_choose() -> Self {
        Self(MeasureErrorKind::NoEventsWithRoomToChoose)
    }

    pub fn is_no_events_with_room_to_choose(&self) -> bool {
        matches!(self.0, MeasureErrorKind::NoEventsWithRoomToChoose)
    }
}

#[derive(Debug)]
enum MeasureErrorKind {
    NoEventsWithRoomToChoose,
}

impl std::fmt::Display for MeasureError {
    fn fmt(&self, formatter: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        match self.0 {
            MeasureErrorKind::NoEventsWithRoomToChoose => {
                write!(
                    formatter,
                    "選ぶ余地のある判断イベントが1件も無いので、負の対数尤度を測れません"
                )
            }
        }
    }
}

impl std::error::Error for MeasureError {}
