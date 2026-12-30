# nbtcp

### Wire Format

- Action: 1 byte
  - 0x00 (Parse) - `parse :: Protocol -> Payload -> Maybe (Either Bytes String)`
    1. Protocol: 1 byte
      - From: 4 leftmost bits
        - 0x0: NBT
        - 0x1: SNBT
      - To: 4 rightmost bits
        - 0x0: NBT
        - 0x1: SNBT
    2. Payload Length: 4 bytes (big-endian)
    3. Payload
      - If From Protocol is NBT: 
        - Unnamed tag in binary (e.g. `0a0a 0000 0100 0141 ff00 00`)
      - If From Protocol is SNBT: 
        - Any tag in SNBT (e.g. `{test: 127}`)
  - 0x01 - `compare :: Protocol -> Int -> Int -> Payload -> Payload -> Maybe bool`
    1. Protocol: 1 byte
      - Left: 4 leftmost bits
        - 0x0: NBT
        - 0x1: SNBT
      - Right: 4 rightmost bits
        - 0x0: NBT
        - 0x1: SNBT
    2. Left Payload Length: 4 bytes (big-endian)
    3. Right Payload Length: 4 bytes (big-endian)
    4. Left Payload
      - If Left Protocol is NBT: 
        - Unnamed tag in binary (e.g. `0a0a 0000 0100 0141 ff00 00`)
      - If Left Protocol is SNBT: 
        - Any tag in SNBT (e.g. `{test: 127}`)
    5. Right Payload
      - If Right Protocol is NBT: 
        - Unnamed tag in binary (e.g. `0a0a 0000 0100 0141 ff00 00`)
      - If Right Protocol is SNBT: 
        - Any tag in SNBT (e.g. `{test: 127}`)


### Configuration

Configure port with JVM property `-Dnbtcp_port`.
