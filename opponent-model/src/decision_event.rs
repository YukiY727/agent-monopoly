use serde::Deserialize;

/// 判断イベント。プレイヤーが何かを選んだ瞬間の記録1件。
#[derive(Debug, Deserialize)]
pub struct DecisionEvent {
    choices: Vec<Choice>,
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
    pub fn parse(line: &str) -> Result<Self, ParseError> {
        serde_json::from_str(line).map_err(ParseError)
    }

    pub fn choices(&self) -> &[Choice] {
        &self.choices
    }

    pub fn chosen(&self) -> Choice {
        self.chosen
    }
}

/// 判断イベントを読むのに失敗したこと。
///
/// Why not: serde_json::Error をそのまま返さないのは、
/// JSON を読むライブラリを替えても、呼ぶ側を直さずに済むようにするため。
#[derive(Debug)]
pub struct ParseError(serde_json::Error);

impl std::fmt::Display for ParseError {
    fn fmt(&self, formatter: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        write!(formatter, "判断イベントを読めませんでした: {}", self.0)
    }
}

impl std::error::Error for ParseError {}
