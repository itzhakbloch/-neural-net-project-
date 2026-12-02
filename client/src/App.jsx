import { useState } from "react";
function App() {
  const [x1, setX1] = useState(0);
  const [x2, setX2] = useState(0);
  const [prediction, setPrediction] = useState(null);

  async function askServer() {
    const response = await fetch("http://localhost:8080/predict?x1=" + x1 + "&x2=" + x2);
    const data = await response.json();
    setPrediction(data.prediction[0]);
  }

  return (
    <div>
      <h1>XOR Neural Network</h1>
      <button onClick={() => setX1(x1 === 1 ? 0 : 1)}> Input 1: {x1}</button>
      <button onClick={() => setX2(x2 === 1 ? 0 : 1)}>  Input 2: {x2}</button>
      <button onClick={askServer}>Predict!</button>
      <p>Prediction: {prediction}</p>
    </div>
  )
} export default App;