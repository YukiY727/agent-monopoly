//! 相手行動モデル。
//!
//! Kotlin のエンジンが出力した判断イベントのログから、
//! 相手プレイヤーが各選択肢を選ぶ確率を学習し、予測する。

mod average_player_model;
mod choice_probability;
mod decision_event;
mod learn_error;
mod measure_error;
mod negative_log_likelihood;

pub use average_player_model::AveragePlayerModel;
pub use choice_probability::ChoiceProbability;
pub use decision_event::{Choice, Choices, DecisionEvent, ParseError};
pub use learn_error::LearnError;
pub use measure_error::MeasureError;
pub use negative_log_likelihood::NegativeLogLikelihood;
