import React from 'react';
import './AddIngredient.css';
import {Button, Col, Form, Row} from "react-bootstrap";

const UNITS = ['PIECE', 'GRAMM', 'KILOGRAMM', 'LITRE', 'DECILITRE']

const AddIngredient = ({ingredient, updateIngredient, removeIngredient}) => {

    const update = (event) => updateIngredient({...ingredient, [event.target.name]: event.target.value})

    return (
        <Row>
            <Col>
                <Form.Control name="name" placeholder="Name" aria-label="Ingredient name"
                              value={ingredient.name} onChange={update} required/>
            </Col>
            <Col>
                <Form.Select name="unit" aria-label="Unit" value={ingredient.unit} onChange={update}>
                    {UNITS.map(unit => <option key={unit}>{unit}</option>)}
                </Form.Select>
            </Col>
            <Col>
                <Form.Control name="amount" type="number" min="1" placeholder="Quantity" aria-label="Quantity"
                              value={ingredient.amount} onChange={update} required/>
            </Col>
            <Col xs={1}>
                <Button onClick={() => removeIngredient(ingredient)} variant='outline-dark' className="mb-1"
                        aria-label="Remove ingredient">x</Button>
            </Col>
        </Row>
    )
}

export default AddIngredient;
