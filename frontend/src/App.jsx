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
    const [result, setResult] = useState(null)
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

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

    const handleCalculate = async () => {
        if (Object.values(inputs).some(value => value.trim() === '')) {
            setError("Please fill all fields.")
            return
        }

        if (
            Number(inputs.underlyingPrice) <= 0 ||
            Number(inputs.strikePrice) <= 0 ||
            Number(inputs.volatility) <= 0
        ) {
            setError("Prices and volatility must be greater than zero.")
            return
        }

        const pricingData = {
            underlyingPrice: Number(inputs.underlyingPrice),
            strikePrice: Number(inputs.strikePrice),
            volatility: Number(inputs.volatility),
            riskFreeRate: Number(inputs.riskFreeRate),
            expiryDate: inputs.expiryDate
        }

        setLoading(true)
        setError('')
        setResult(null)

        try {
            const response = await fetch(
                'http://localhost:8080/api/pricing/calculate',
                {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify(pricingData)
                }
            )

            if (!response.ok) {
                throw new Error('Pricing calculation failed.')
            }

            const data = await response.json()
            setResult(data)

        } catch (err) {
            setError(err.message)
        } finally {
            setLoading(false)
        }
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
                    {loading && <p>Calculating...</p>}

                    {error && <p>{error}</p>}

                    {result && (
                        <div>
                            <h2>Pricing Results</h2>
                            <p>Call Price: {result.callPrice.toFixed(2)}</p>
                            <p>Put Price: {result.putPrice.toFixed(6)}</p>
                            <p>Time to Expiry: {result.timeToExpiry.toFixed(6)}</p>
                            <h3>Option Greeks</h3>

                            <p>Call Delta: {result.callDelta.toFixed(6)}</p>
                            <p>Put Delta: {result.putDelta.toFixed(6)}</p>
                            <p>Gamma: {result.gamma.toFixed(6)}</p>
                            <p>Call Theta: {result.callTheta.toFixed(6)}</p>
                            <p>Put Theta: {result.putTheta.toFixed(6)}</p>
                            <p>Vega: {result.vega.toFixed(6)}</p>
                        </div>
                    )}

                </section>


            </main>

        </div>
    )
}

export default App
