use serde::Deserialize;

/// 判断イベント。プレイヤーが何かを選んだ瞬間の記録1件。
#[derive(Debug, Deserialize)]
pub struct DecisionEvent {
    chosen: Choice,
}

/// 選択肢。そのとき選べた行動の1つ。
#[derive(Debug, Clone, Copy, PartialEq, Eq, Deserialize)]
#[serde(rename_all = "snake_case")]
pub enum Choice {
    Buy,
    Pass,
}

impl DecisionEvent {
    /// JSON の1行を判断イベントに変える。
    pub fn parse(line: &str) -> Result<Self, serde_json::Error> {
        serde_json::from_str(line)
    }

    pub fn chosen(&self) -> Choice {
        self.chosen
    }
}
