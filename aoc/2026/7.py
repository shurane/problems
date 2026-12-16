import re
from pprint import pformat

#A is at 10606,13707
abs_coords = re.compile(r"(\w+) is at (\d+),(\d+)")
#B is +17,-161 from A
rel_coords = re.compile(r"(\w+) is ([-+]\d+),([-+]\d+) from (\w+)")
#SHOVEL is between F and C
between_coords = re.compile(r"(\w+) is between (\w+) and (\w+)")

# pattern = re.compile(
#     r"(?|"
#     r"(?P<abs>(\w+) is at (\d+),(\d+))|"
#     r"(?P<rel>(\w+) is ([-+]\d+),([-+]\d+) from (\w+))|"
#     r"(?P<between>(\w+) is between (\w+) and (\w+))"
#     r")"
# )

def dfs(coords: dict, needle: str) -> (int, int):
    value = coords[needle]

    match value:
        case ("abs", y, x):
            return (y, x)
        case ("rel", dy, dx, relative_to):
            ry, rx = dfs(coords, relative_to)
            y, x = ry + dy, rx + dx
            coords[needle] = ("abs", needle, y, x)
            return (y, x)
        case ("between", a, b):
            ay, ax = dfs(coords, a)
            by, bx = dfs(coords, b)

            y = (ay + by) // 2
            x = (ax + bx) // 2
            coords[needle] = ("abs", needle, y, x)
            return (y, x)

        case _:
            print("_", value)
            raise Exception

def part1(s: str) -> str:
    coords = dict()
    for line in s.split("\n"):
        if m := abs_coords.fullmatch(line):
            node, y, x = m.groups()
            coords[node] = ("abs", int(y), int(x))
        elif m := rel_coords.fullmatch(line):
            node, dy, dx, relative_to = m.groups()
            coords[node] = ("rel", int(dy), int(dx), relative_to)
        elif m := between_coords.fullmatch(line):
            node, left, right = m.groups()
            coords[node] = ("between", left, right)

    print("before: ", pformat(coords), "\n")
    y, x = dfs(coords, "SHOVEL")
    print(" after: ", pformat(coords))
    print(f"{y},{x}")
    # xxx = dfs(coords, "X")
    # print(f"{xxx}")

# for filename in ["7.sample.in"]:
for filename in ["7.in"]:
    with open(filename) as f:
        content = f.read()
        part1(content)
