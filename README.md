# nbtcp

### Wire Format

- Header
  - Protocol: 1 byte
    - From: 4 leftmost bits
      - 0x0: NBT
      - 0x1: SNBT
    - To: 4 rightmost bits
      - 0x0: NBT
      - 0x1: SNBT
- Payload: the rest of the packet
  - If From Protocol is NBT: 
    - Unnamed tag in binary (e.g. `0a0a 0000 0100 0141 ff00 00`)
  - If From Protocol is SNBT: 
    - Any tag in SNBT (e.g. `{test: 127}`)

### Configuration

Configure port with JVM property `-Dnbtcp_port`.
