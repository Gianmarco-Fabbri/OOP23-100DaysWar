<p align="center">
  <img src="../../../../../../../docs/images/banners/commons.svg" alt="Commons: tools shared by the whole army" width="100%">
</p>

<p align="center">
  <a href="../../../../../../../README.md"><img src="../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../README.md"><img src="../../../../../../../docs/images/buttons/source.svg" alt="Source" width="160"></a>
  <a href="../model/README.md"><img src="../../../../../../../docs/images/buttons/model.svg" alt="Model" width="160"></a>
  <a href="../controller/README.md"><img src="../../../../../../../docs/images/buttons/controller.svg" alt="Controller" width="160"></a>
  <br>
  <a href="../view/README.md"><img src="../../../../../../../docs/images/buttons/view.svg" alt="View" width="160"></a>
  <a href="README.md"><img src="../../../../../../../docs/images/buttons/commons-current.svg" alt="Commons (this page)" width="160"></a>
  <a href="../../../../../resources/README.md"><img src="../../../../../../../docs/images/buttons/resources.svg" alt="Resources" width="160"></a>
  <a href="../../../../../../test/README.md"><img src="../../../../../../../docs/images/buttons/test.svg" alt="Tests" width="160"></a>
</p>

# `commons`

The toolbox of the project: the two interfaces of the observer pattern and a few utilities, used by model, view and controller alike. Nothing here knows the rules of the game.

## <img src="../../../../../../../docs/images/icons/bell.svg" alt="" width="32" align="absmiddle"> Patterns

[Observable](patterns/Observable.java) and [Observer](patterns/Observer.java) are the whole pattern:

```java
public interface Observable<T> {
    void attach(Observer<T> observer);
    void detach(Observer<T> observer);
}

public interface Observer<T> {
    void update(T source);
}
```

The type `T` is the news that travels. A unit sends the pair of itself and a cell, so the map knows who wants to do what, and where. The complete list is in the README of the [model](../model/README.md).

## <img src="../../../../../../../docs/images/icons/commons.svg" alt="" width="32" align="absmiddle"> Utilities

| Class | What it is for |
|:--|:--|
| [Position](utilities/api/Position.java), [PositionImpl](utilities/impl/PositionImpl.java) | The coordinates of a cell: `x` grows to the right, `y` grows downwards |
| [Direction](utilities/impl/Direction.java) | `UP`, `DOWN`, `LEFT` and `RIGHT`, each with the step to add to a position |
| [Pair](utilities/impl/Pair.java) | Two values that travel together, for example the selected unit and its cell |
| [Score](utilities/impl/Score.java) | A number that can be compared: the bot gives one to each of its possible actions |
| [ResourceGenerator](utilities/api/ResourceGenerator.java) | Anything that gives coins to who observes it: the [days](../model/turn/api/GameDay.java) and the [bonus cells](../model/cell/api/BonusCell.java) |
| [IconLoader](utilities/impl/IconLoader.java) | Loads a picture from the resources; if it is missing, it returns an empty icon and writes a warning |
| [LoadPixelFont](utilities/impl/LoadPixelFont.java) | Loads the pixel font of the game; if it is missing, it falls back to Arial |

## <img src="../../../../../../../docs/images/icons/key.svg" alt="" width="32" align="absmiddle"> Good to know

- `Position` and `Score` can be serialized, because they end up in the [saved matches](../model/savedata/README.md).
- The picture paths accepted by `IconLoader` are relative to [`src/main/resources`](../../../../../resources/README.md), with or without the first slash.

<p align="center">
  <img src="../../../../../../../docs/images/divider.svg" alt="" width="100%">
</p>

<p align="center">
  <a href="../view/README.md"><img src="../../../../../../../docs/images/buttons/view-previous.svg" alt="Previous page: View" width="160"></a>
  <a href="../../../../../../../README.md"><img src="../../../../../../../docs/images/buttons/home.svg" alt="Home" width="160"></a>
  <a href="../../../../../resources/README.md"><img src="../../../../../../../docs/images/buttons/resources-next.svg" alt="Next page: Resources" width="160"></a>
</p>

<p align="center">
  <a href="../../../../../../../README.md"><img src="../../../../../../../docs/images/footer.svg" alt="Made with love at the University of Bologna" width="100%"></a>
</p>
