//! 相手行動モデル。
//!
//! Kotlin のエンジンが出力した判断イベントのログから、
//! 相手プレイヤーが各選択肢を選ぶ確率を学習し、予測する。

mod decision_event;

pub use decision_event::{Choice, Choices, DecisionEvent, ParseError};
