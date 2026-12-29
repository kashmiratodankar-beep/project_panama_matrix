import './App.css'
import {useState} from 'react'

function App() {
    const [inputs, setInputs] = useState({
        underlyingPrice: '',
        strikePrice: '',
        volatility: '',
        riskFreeRate: '',
        expiryDate: ''
    })
    const handleChange = (event) => {
        const {name, value} = event.target

        setInputs((previousInputs) => ({
            ...previousInputs,
            [name]: value
        }))
    }
    const today = new Date()

    const minExpiryDate = new Date(
        today.getTime() - today.getTimezoneOffset() * 60000
    ).toISOString().split('T')[0]

    const handleCalculate = () => {
        if (
            !inputs.underlyingPrice ||
            !inputs.strikePrice ||
            !inputs.volatility ||
            !inputs.riskFreeRate ||
            !inputs.expiryDate
        ) {
            alert("Please fill in all pricing parameters.")
            return
        }
        const underlyingPrice = Number(inputs.underlyingPrice)
        const strikePrice = Number(inputs.strikePrice)
        const volatility = Number(inputs.volatility)

        if (
            underlyingPrice <= 0 ||
            strikePrice <= 0 ||
            volatility <= 0
        ) {
            alert("Underlying Price, Strike Price and Volatility must be greater than zero.")
            return
        }
        const selectedDate = inputs.expiryDate

        if (selectedDate <= minExpiryDate) {
            alert("Expiry date must be in the future.")
            return
        }
        const pricingData = {
            underlyingPrice: Number(inputs.underlyingPrice),
            strikePrice: Number(inputs.strikePrice),
            volatility: Number(inputs.volatility),
            riskFreeRate: Number(inputs.riskFreeRate),
            expiryDate: inputs.expiryDate
        }

        console.log("Pricing Data:", pricingData)
    }
    return (
        <div className="app-container">

            <header className="dashboard-header">

                <div className="brand">
                    PANAMA<span>MATRIX</span>
                </div>

                <div className="engine-status">
                    ● PRICING ENGINE READY
                </div>

            </header>

            <main className="dashboard-content">

                <h1 className="dashboard-title">
                    Options Pricing Dashboard
                </h1>

                <p className="dashboard-subtitle">
                    Quantitative Analytics &amp; Derivatives Pricing
                </p>


                <section className="pricing-section">
                  <pre>
    {JSON.stringify(inputs, null, 2)}
</pre>

                    <h2>Pricing Parameters</h2>

                    <div className="input-grid">


                        <div className="input-group">
                            <label>Underlying Price (S)</label>
                            <input
                                type="number"
                                name="underlyingPrice"
                                value={inputs.underlyingPrice}
                                onChange={handleChange}
                                placeholder="100.00"
                            />
                        </div>

                        <div className="input-group">
                            <label>Strike Price (K)</label>
                            <input
                                type="number"
                                name="strikePrice"
                                value={inputs.strikePrice}
                                onChange={handleChange}
                                placeholder="100.00"
                            />
                        </div>

                        <div className="input-group">
                            <label>Volatility (σ)</label>
                            <input
                                type="number"
                                name="volatility"
                                value={inputs.volatility}
                                onChange={handleChange}
                                placeholder="0.30"
                            />
                        </div>

                        <div className="input-group">
                            <label>Risk-Free Rate (r)</label>
                            <input
                                type="number"
                                name="riskFreeRate"
                                value={inputs.riskFreeRate}
                                onChange={handleChange}
                                placeholder="0.05"
                            />
                        </div>

                        <div className="input-group">
                            <label>Expiry Date</label>
                            <input
                                type="date"
                                name="expiryDate"
                                value={inputs.expiryDate}
                                onChange={handleChange}
                                min={minExpiryDate}
                            />
                        </div>


                    </div>

                    <button
                        className="calculate-button"
                        onClick={handleCalculate}
                    >
                        Calculate Option Prices
                    </button>

                </section>


            </main>

        </div>
    )
}

export default App
