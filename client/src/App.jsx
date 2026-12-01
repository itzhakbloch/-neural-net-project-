import { useState } from "react";
function App() {
  const [x1, setX1] = useState(0);
  const [x2, setX2] = useState(0);
  const [prediction, setPrediction] = useState(null);
  const [lossHistory, setLossHistory] = useState([]);

  async function askServer() {
    const response = await fetch("http://localhost:8080/predict?x1=" + x1 + "&x2=" + x2);
    const data = await response.json();
    setPrediction(data.prediction[0]);
  }
  async function trainNetwork() {
    const response = await fetch("http://localhost:8080/train");
    const data = await response.json();
    setLossHistory(data.loss);
    setPrediction(null);
  }
  function renderBar(value, index) {

    return (
      <div
        key={index}
        style={{
          width: "8px",
          backgroundColor: "#4caf50",
          height: Math.max(value * 700, 2)
        }}>
      </div>
    )
  }

  return (
    <div>
      <h1>XOR Neural Network</h1>
      <button onClick={() => setX1(x1 === 1 ? 0 : 1)}> Input 1: {x1}</button>
      <button onClick={() => setX2(x2 === 1 ? 0 : 1)}>  Input 2: {x2}</button>
      <button onClick={askServer}>Predict!</button>
      <button onClick={trainNetwork}>Train Network!</button>
      <p>Prediction: {prediction}</p>
      <div
        style={{
          display: "flex",
          alignItems: "flex-end",
          gap: "3px",
          height: "200px",
          marginTop: "20px",
          borderBottom: "1px solid gray"
        }}>
        {lossHistory.map(renderBar)}
      </div>
    </div>
  )
} export default App;